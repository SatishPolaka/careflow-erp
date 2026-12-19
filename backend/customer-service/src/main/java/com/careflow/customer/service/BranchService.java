package com.careflow.customer.service;

import com.careflow.customer.common.exception.*;
import com.careflow.customer.domain.entity.*;
import com.careflow.customer.domain.repository.*;
import com.careflow.customer.dto.request.BranchRequest;
import com.careflow.customer.dto.response.BranchResponse;
import com.careflow.customer.mapper.CustomerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BranchService {
    private final CustomerRepository customerRepo;
    private final CustomerBranchRepository branchRepo;
    private final CustomerAddressRepository addressRepo;

    public BranchService(CustomerRepository customerRepo, CustomerBranchRepository branchRepo, CustomerAddressRepository addressRepo) {
        this.customerRepo = customerRepo;
        this.branchRepo = branchRepo;
        this.addressRepo = addressRepo;
    }

    @Transactional
    public BranchResponse add(Long customerId, BranchRequest req) {
        Customer c = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
        if (branchRepo.existsByCustomerIdAndBranchCode(customerId, req.getBranchCode())) {
            throw new ConflictException("Branch code already exists for this customer: " + req.getBranchCode());
        }
        CustomerAddress address = null;
        if (req.getAddressId() != null) {
            address = addressRepo.findByIdAndCustomerId(req.getAddressId(), customerId)
                    .orElseThrow(() -> new BusinessRuleException("Address does not belong to this customer"));
        }
        CustomerBranch b = new CustomerBranch();
        b.setCustomer(c);
        b.setBranchCode(req.getBranchCode());
        b.setBranchName(req.getBranchName());
        b.setBranchManager(req.getBranchManager());
        b.setPhone(req.getPhone());
        b.setEmail(req.getEmail());
        b.setAddress(address);
        return CustomerMapper.toBranch(branchRepo.save(b));
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> list(Long customerId, boolean activeOnly) {
        return branchRepo.findByCustomerIdAndIsActive(customerId, activeOnly)
                .stream().map(CustomerMapper::toBranch).toList();
    }

    @Transactional
    public BranchResponse update(Long customerId, Long branchId, BranchRequest req) {
        CustomerBranch b = branchRepo.findByIdAndCustomerId(branchId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId));
        CustomerAddress address = null;
        if (req.getAddressId() != null) {
            address = addressRepo.findByIdAndCustomerId(req.getAddressId(), customerId)
                    .orElseThrow(() -> new BusinessRuleException("Address does not belong to this customer"));
        }
        b.setBranchCode(req.getBranchCode());
        b.setBranchName(req.getBranchName());
        b.setBranchManager(req.getBranchManager());
        b.setPhone(req.getPhone());
        b.setEmail(req.getEmail());
        b.setAddress(address);
        return CustomerMapper.toBranch(branchRepo.save(b));
    }

    @Transactional
    public void deactivate(Long customerId, Long branchId) {
        CustomerBranch b = branchRepo.findByIdAndCustomerId(branchId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId));
        b.setIsActive(false);
        branchRepo.save(b);
    }
}