package com.careflow.purchasing.service;

import com.careflow.purchasing.common.PageResponse;
import com.careflow.purchasing.common.exception.BusinessRuleException;
import com.careflow.purchasing.common.exception.ResourceNotFoundException;
import com.careflow.purchasing.domain.entity.Supplier;
import com.careflow.purchasing.domain.repository.SupplierRepository;
import com.careflow.purchasing.dto.request.ChangeSupplierStatusRequest;
import com.careflow.purchasing.dto.request.SupplierRequest;
import com.careflow.purchasing.dto.response.SupplierResponse;
import com.careflow.purchasing.dto.response.SupplierSummaryResponse;
import com.careflow.purchasing.mapper.PurchasingMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {
    private final SupplierRepository repo;
    public SupplierService(SupplierRepository repo) { this.repo = repo; }

    @Transactional
    public SupplierResponse create(SupplierRequest req) {
        Supplier s = new Supplier();
        s.setSupplierNumber(repo.nextSupplierNumber());
        apply(s, req);
        s.setStatus("ACTIVE");
        return PurchasingMapper.toSupplier(repo.save(s));
    }

    @Transactional(readOnly = true)
    public SupplierResponse getById(Long id) {
        Supplier s = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
        return PurchasingMapper.toSupplier(s);
    }

    @Transactional(readOnly = true)
    public SupplierResponse getByNumber(String number) {
        Supplier s = repo.findBySupplierNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + number));
        return PurchasingMapper.toSupplier(s);
    }

    @Transactional(readOnly = true)
    public PageResponse<SupplierSummaryResponse> list(String search, String status, Pageable pageable) {
        Page<Supplier> page = repo.search(search, status, pageable);
        return new PageResponse<>(page.map(PurchasingMapper::toSupplierSummary));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest req) {
        Supplier s = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
        apply(s, req);
        return PurchasingMapper.toSupplier(repo.save(s));
    }

    @Transactional
    public SupplierResponse changeStatus(Long id, ChangeSupplierStatusRequest req) {
        Supplier s = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
        s.setStatus(req.getStatus());
        return PurchasingMapper.toSupplier(repo.save(s));
    }

    private void apply(Supplier s, SupplierRequest req) {
        s.setSupplierName(req.getSupplierName());
        s.setContactPerson(req.getContactPerson());
        s.setEmail(req.getEmail());
        s.setPhone(req.getPhone());
        s.setAddressLine1(req.getAddressLine1());
        s.setCity(req.getCity());
        s.setState(req.getState());
        s.setCountry(req.getCountry());
        s.setPostalCode(req.getPostalCode());
        s.setPaymentTerms(req.getPaymentTerms());
        s.setTaxId(req.getTaxId());
    }
}