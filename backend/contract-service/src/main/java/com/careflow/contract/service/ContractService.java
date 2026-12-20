package com.careflow.contract.service;

import com.careflow.contract.client.ProductClient;
import com.careflow.contract.client.dto.ProductClientDto;
import com.careflow.contract.common.PageResponse;
import com.careflow.contract.common.exception.BusinessRuleException;
import com.careflow.contract.common.exception.ConflictException;
import com.careflow.contract.common.exception.ResourceNotFoundException;
import com.careflow.contract.domain.entity.*;
import com.careflow.contract.domain.repository.ContractRepository;
import com.careflow.contract.dto.request.*;
import com.careflow.contract.dto.response.*;
import com.careflow.contract.mapper.ContractMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class ContractService {

    private static final Set<String> VALID = Set.of("DRAFT", "ACTIVE", "EXPIRED", "TERMINATED");

    private final ContractRepository repo;
    private final ProductClient productClient;

    public ContractService(ContractRepository repo, ProductClient productClient) {
        this.repo = repo;
        this.productClient = productClient;
    }

    @Transactional
    public ContractResponse create(CreateContractRequest req) {
        validateDates(req.getStartDate(), req.getEndDate());

        Contract c = new Contract();
        c.setContractNumber(repo.nextContractNumber());
        c.setCustomerId(req.getCustomerId());
        c.setCustomerName(req.getCustomerName());
        c.setContractName(req.getContractName());
        c.setStartDate(req.getStartDate());
        c.setEndDate(req.getEndDate());
        c.setVolumeDiscountPercentage(req.getVolumeDiscountPercentage() != null ? req.getVolumeDiscountPercentage() : BigDecimal.ZERO);
        c.setMinOrderValue(req.getMinOrderValue() != null ? req.getMinOrderValue() : BigDecimal.ZERO);
        c.setPaymentTerms(req.getPaymentTerms());
        c.setNotes(req.getNotes());
        c.setCreatedBy(req.getCreatedBy());
        c.setStatus("DRAFT");

        if (req.getItems() != null) {
            for (ContractItemRequest ir : req.getItems()) {
                ProductClientDto prod = productClient.getProduct(ir.getProductId());
                if (!"ACTIVE".equalsIgnoreCase(prod.productStatus()))
                    throw new BusinessRuleException("Product is not active: " + prod.id());
                ContractItem ci = new ContractItem();
                ci.setContract(c);
                ci.setProductId(prod.id());
                ci.setProductCode(prod.productCode());
                ci.setProductName(prod.productName());
                ci.setUnitPrice(ir.getUnitPrice());
                ci.setMaxQuantity(ir.getMaxQuantity());
                c.getItems().add(ci);
            }
        }

        ContractStatusHistory h = new ContractStatusHistory();
        h.setContract(c);
        h.setFromStatus(null);
        h.setToStatus("DRAFT");
        h.setRemarks("Contract created");
        h.setChangedBy(req.getCreatedBy());
        c.getStatusHistory().add(h);

        return ContractMapper.toDetail(repo.save(c));
    }

    @Transactional(readOnly = true)
    public ContractResponse getById(Long id) {
        return ContractMapper.toDetail(repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id)));
    }

    @Transactional(readOnly = true)
    public ContractResponse getByNumber(String number) {
        return ContractMapper.toDetail(repo.findByContractNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + number)));
    }

    @Transactional(readOnly = true)
    public PageResponse<ContractSummaryResponse> list(String search, String status, Long customerId,
                                                      LocalDate activeOn, Pageable pageable) {
        Page<Contract> page = repo.search(search, status, customerId, activeOn, pageable);
        return new PageResponse<>(page.map(ContractMapper::toSummary));
    }

    @Transactional
    public ContractResponse update(Long id, CreateContractRequest req) {
        Contract c = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
        if (!"DRAFT".equals(c.getStatus()))
            throw new ConflictException("Cannot modify contract in status " + c.getStatus());

        validateDates(req.getStartDate(), req.getEndDate());
        c.setCustomerId(req.getCustomerId());
        c.setCustomerName(req.getCustomerName());
        c.setContractName(req.getContractName());
        c.setStartDate(req.getStartDate());
        c.setEndDate(req.getEndDate());
        c.setVolumeDiscountPercentage(req.getVolumeDiscountPercentage() != null ? req.getVolumeDiscountPercentage() : BigDecimal.ZERO);
        c.setMinOrderValue(req.getMinOrderValue() != null ? req.getMinOrderValue() : BigDecimal.ZERO);
        c.setPaymentTerms(req.getPaymentTerms());
        c.setNotes(req.getNotes());

        c.getItems().clear();
        if (req.getItems() != null) {
            for (ContractItemRequest ir : req.getItems()) {
                ProductClientDto prod = productClient.getProduct(ir.getProductId());
                if (!"ACTIVE".equalsIgnoreCase(prod.productStatus()))
                    throw new BusinessRuleException("Product is not active: " + prod.id());
                ContractItem ci = new ContractItem();
                ci.setContract(c);
                ci.setProductId(prod.id());
                ci.setProductCode(prod.productCode());
                ci.setProductName(prod.productName());
                ci.setUnitPrice(ir.getUnitPrice());
                ci.setMaxQuantity(ir.getMaxQuantity());
                c.getItems().add(ci);
            }
        }
        return ContractMapper.toDetail(repo.save(c));
    }

    @Transactional
    public ContractResponse changeStatus(Long id, ChangeContractStatusRequest req) {
        Contract c = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
        String from = c.getStatus();
        String to = req.getStatus();
        if (!VALID.contains(to))
            throw new BusinessRuleException("Invalid status: " + to);
        if (!isAllowedTransition(from, to))
            throw new ConflictException("Invalid status transition: " + from + " -> " + to);

        c.setStatus(to);
        ContractStatusHistory h = new ContractStatusHistory();
        h.setContract(c);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setRemarks(req.getRemarks());
        h.setChangedBy(req.getChangedBy());
        c.getStatusHistory().add(h);
        return ContractMapper.toDetail(repo.save(c));
    }

    @Transactional(readOnly = true)
    public List<ContractStatusHistoryResponse> history(Long id) {
        Contract c = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
        return c.getStatusHistory().stream().map(ContractMapper::toHistory).toList();
    }

    @Transactional(readOnly = true)
    public ContractSummaryCounts summary() {
        List<Contract> activeContracts = repo.findAll().stream()
                .filter(c -> "ACTIVE".equals(c.getStatus())).toList();
        BigDecimal avg = BigDecimal.ZERO;
        if (!activeContracts.isEmpty()) {
            BigDecimal sum = activeContracts.stream()
                    .map(Contract::getVolumeDiscountPercentage)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avg = sum.divide(BigDecimal.valueOf(activeContracts.size()), 2, RoundingMode.HALF_UP);
        }
        return new ContractSummaryCounts(
                repo.count(),
                repo.countByStatus("DRAFT"),
                repo.countByStatus("ACTIVE"),
                repo.countByStatus("EXPIRED"),
                repo.countByStatus("TERMINATED"),
                avg
        );
    }

    private boolean isAllowedTransition(String from, String to) {
        return switch (from) {
            case "DRAFT" -> to.equals("ACTIVE") || to.equals("TERMINATED");
            case "ACTIVE" -> to.equals("EXPIRED") || to.equals("TERMINATED");
            case "EXPIRED", "TERMINATED" -> false;
            default -> false;
        };
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null)
            throw new BusinessRuleException("startDate and endDate are required");
        if (end.isBefore(start))
            throw new BusinessRuleException("endDate cannot be before startDate");
    }
}