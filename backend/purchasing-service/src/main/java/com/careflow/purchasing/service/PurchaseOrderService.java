package com.careflow.purchasing.service;

import com.careflow.purchasing.client.ProductClient;
import com.careflow.purchasing.client.dto.ProductClientDto;
import com.careflow.purchasing.common.PageResponse;
import com.careflow.purchasing.common.exception.BusinessRuleException;
import com.careflow.purchasing.common.exception.ConflictException;
import com.careflow.purchasing.common.exception.ResourceNotFoundException;
import com.careflow.purchasing.domain.entity.*;
import com.careflow.purchasing.domain.repository.PurchaseOrderRepository;
import com.careflow.purchasing.domain.repository.SupplierRepository;
import com.careflow.purchasing.dto.request.*;
import com.careflow.purchasing.dto.response.*;
import com.careflow.purchasing.mapper.PurchasingMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class PurchaseOrderService {

    private static final Set<String> VALID = Set.of(
            "DRAFT", "APPROVED", "ORDERED", "PARTIALLY_RECEIVED", "RECEIVED", "CANCELLED");

    private final PurchaseOrderRepository poRepo;
    private final SupplierRepository supplierRepo;
    private final ProductClient productClient;

    public PurchaseOrderService(PurchaseOrderRepository poRepo, SupplierRepository supplierRepo, ProductClient productClient) {
        this.poRepo = poRepo;
        this.supplierRepo = supplierRepo;
        this.productClient = productClient;
    }

    @Transactional
    public PoResponse create(CreatePurchaseOrderRequest req) {
        validateDates(req.getOrderDate(), req.getExpectedDeliveryDate());
        if (req.getItems() == null || req.getItems().isEmpty())
            throw new BusinessRuleException("PO must contain at least one item");

        Supplier s = supplierRepo.findById(req.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + req.getSupplierId()));
        if (!"ACTIVE".equalsIgnoreCase(s.getStatus()))
            throw new BusinessRuleException("Supplier is not active: " + s.getId());

        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber(poRepo.nextPoNumber());
        po.setSupplierId(s.getId());
        po.setSupplierName(s.getSupplierName());
        po.setCurrencyCode("INR");
        po.setOrderDate(req.getOrderDate());
        po.setExpectedDeliveryDate(req.getExpectedDeliveryDate());
        po.setNotes(req.getNotes());
        po.setCreatedBy(req.getCreatedBy());
        po.setStatus("DRAFT");

        for (PurchaseOrderItemRequest ir : req.getItems()) {
            ProductClientDto p = productClient.getProduct(ir.getProductId());
            if (!"ACTIVE".equalsIgnoreCase(p.productStatus()))
                throw new BusinessRuleException("Product is not active: " + ir.getProductId());
            po.getItems().add(buildItem(po, ir, p));
        }

        recalc(po);

        PoStatusHistory h = new PoStatusHistory();
        h.setPurchaseOrder(po);
        h.setFromStatus(null);
        h.setToStatus("DRAFT");
        h.setRemarks("PO created");
        h.setChangedBy(req.getCreatedBy());
        po.getStatusHistory().add(h);

        return PurchasingMapper.toPo(poRepo.save(po));
    }

    @Transactional(readOnly = true)
    public PoResponse getById(Long id) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + id));
        return PurchasingMapper.toPo(po);
    }

    @Transactional(readOnly = true)
    public PoResponse getByNumber(String poNumber) {
        PurchaseOrder po = poRepo.findByPoNumber(poNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + poNumber));
        return PurchasingMapper.toPo(po);
    }

    @Transactional(readOnly = true)
    public PageResponse<PoSummaryResponse> list(String search, String status, Long supplierId,
                                                LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        Page<PurchaseOrder> page = poRepo.search(search, status, supplierId, dateFrom, dateTo, pageable);
        return new PageResponse<>(page.map(PurchasingMapper::toPoSummary));
    }

    @Transactional
    public PoResponse update(Long id, CreatePurchaseOrderRequest req) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + id));
        if (!"DRAFT".equals(po.getStatus()))
            throw new ConflictException("Cannot modify PO in status " + po.getStatus());

        validateDates(req.getOrderDate(), req.getExpectedDeliveryDate());
        if (req.getItems() == null || req.getItems().isEmpty())
            throw new BusinessRuleException("PO must contain at least one item");

        Supplier s = supplierRepo.findById(req.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (!"ACTIVE".equalsIgnoreCase(s.getStatus()))
            throw new BusinessRuleException("Supplier is not active");

        po.setSupplierId(s.getId());
        po.setSupplierName(s.getSupplierName());
        po.setOrderDate(req.getOrderDate());
        po.setExpectedDeliveryDate(req.getExpectedDeliveryDate());
        po.setNotes(req.getNotes());

        po.getItems().clear();
        for (PurchaseOrderItemRequest ir : req.getItems()) {
            ProductClientDto p = productClient.getProduct(ir.getProductId());
            if (!"ACTIVE".equalsIgnoreCase(p.productStatus()))
                throw new BusinessRuleException("Product is not active: " + ir.getProductId());
            po.getItems().add(buildItem(po, ir, p));
        }
        recalc(po);
        return PurchasingMapper.toPo(poRepo.save(po));
    }

    @Transactional
    public PoResponse changeStatus(Long id, ChangePoStatusRequest req) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + id));

        String from = po.getStatus();
        String to = req.getStatus();
        if (!VALID.contains(to))
            throw new BusinessRuleException("Invalid status: " + to);
        if ("PARTIALLY_RECEIVED".equals(to) || "RECEIVED".equals(to))
            throw new BusinessRuleException("Received statuses are set automatically via goods receipts");
        if ("CANCELLED".equals(to) && po.getItems().stream().anyMatch(i -> i.getQuantityReceived() > 0))
            throw new BusinessRuleException("Cannot cancel PO after goods receipt");
        if (!isAllowedTransition(from, to))
            throw new ConflictException("Invalid status transition: " + from + " -> " + to);

        po.setStatus(to);
        PoStatusHistory h = new PoStatusHistory();
        h.setPurchaseOrder(po);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setRemarks(req.getRemarks());
        h.setChangedBy(req.getChangedBy());
        po.getStatusHistory().add(h);
        return PurchasingMapper.toPo(poRepo.save(po));
    }

    @Transactional(readOnly = true)
    public List<PoStatusHistoryResponse> history(Long id) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + id));
        return po.getStatusHistory().stream().map(PurchasingMapper::toPoHistory).toList();
    }

    @Transactional(readOnly = true)
    public PoSummaryCounts summary() {
        return new PoSummaryCounts(
                poRepo.count(),
                poRepo.countByStatus("DRAFT"),
                poRepo.countByStatus("APPROVED"),
                poRepo.countByStatus("ORDERED"),
                poRepo.countByStatus("PARTIALLY_RECEIVED"),
                poRepo.countByStatus("RECEIVED"),
                poRepo.countByStatus("CANCELLED"),
                supplierRepo.count()
        );
    }

    private boolean isAllowedTransition(String from, String to) {
        return switch (from) {
            case "DRAFT" -> to.equals("APPROVED") || to.equals("CANCELLED");
            case "APPROVED" -> to.equals("ORDERED") || to.equals("CANCELLED");
            case "ORDERED" -> to.equals("CANCELLED");
            case "PARTIALLY_RECEIVED" -> false;
            case "RECEIVED", "CANCELLED" -> false;
            default -> false;
        };
    }

    private void validateDates(LocalDate orderDate, LocalDate delivery) {
        if (orderDate == null) throw new BusinessRuleException("Order date is required");
        if (delivery != null && delivery.isBefore(orderDate))
            throw new BusinessRuleException("Expected delivery date cannot be before order date");
    }

    private PurchaseOrderItem buildItem(PurchaseOrder po, PurchaseOrderItemRequest ir, ProductClientDto p) {
        BigDecimal qty = BigDecimal.valueOf(ir.getQuantityOrdered());
        BigDecimal cost = ir.getUnitCost() != null ? ir.getUnitCost()
                : (p.costPrice() != null ? p.costPrice() : BigDecimal.ZERO);
        BigDecimal taxPct = p.taxPercentage() != null ? p.taxPercentage() : BigDecimal.ZERO;

        BigDecimal lineSubtotal = qty.multiply(cost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineTax = lineSubtotal.multiply(taxPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal lineTotal = lineSubtotal.add(lineTax);

        PurchaseOrderItem item = new PurchaseOrderItem();
        item.setPurchaseOrder(po);
        item.setProductId(p.id());
        item.setProductCode(p.productCode());
        item.setProductName(p.productName());
        item.setUomCode(p.uom() != null ? p.uom().uomCode() : null);
        item.setQuantityOrdered(ir.getQuantityOrdered());
        item.setQuantityReceived(0);
        item.setUnitCost(cost);
        item.setTaxPercentage(taxPct);
        item.setLineSubtotal(lineSubtotal);
        item.setLineTax(lineTax);
        item.setLineTotal(lineTotal);
        return item;
    }

    private void recalc(PurchaseOrder po) {
        BigDecimal sub = BigDecimal.ZERO, tax = BigDecimal.ZERO, total = BigDecimal.ZERO;
        for (PurchaseOrderItem i : po.getItems()) {
            sub = sub.add(i.getLineSubtotal());
            tax = tax.add(i.getLineTax());
            total = total.add(i.getLineTotal());
        }
        po.setSubtotal(sub.setScale(2, RoundingMode.HALF_UP));
        po.setTaxTotal(tax.setScale(2, RoundingMode.HALF_UP));
        po.setGrandTotal(total.setScale(2, RoundingMode.HALF_UP));
    }
}