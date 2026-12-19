package com.careflow.customer.service;

import com.careflow.customer.common.exception.*;
import com.careflow.customer.domain.entity.*;
import com.careflow.customer.domain.repository.*;
import com.careflow.customer.dto.request.AddressRequest;
import com.careflow.customer.dto.response.AddressResponse;
import com.careflow.customer.mapper.CustomerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AddressService {
    private final CustomerRepository customerRepo;
    private final CustomerAddressRepository addressRepo;
    private final CustomerBranchRepository branchRepo;

    public AddressService(CustomerRepository customerRepo, CustomerAddressRepository addressRepo, CustomerBranchRepository branchRepo) {
        this.customerRepo = customerRepo;
        this.addressRepo = addressRepo;
        this.branchRepo = branchRepo;
    }

    private void clearDefaults(Long customerId, String type) {
        addressRepo.findByCustomerIdAndIsDefaultTrue(customerId).forEach(a -> {
            boolean applies = ("BILLING".equals(type) && ("BILLING".equals(a.getAddressType()) || "BOTH".equals(a.getAddressType())))
                    || ("SHIPPING".equals(type) && ("SHIPPING".equals(a.getAddressType()) || "BOTH".equals(a.getAddressType())));
            if (applies) {
                a.setIsDefault(false);
                addressRepo.save(a);
            }
        });
    }

    @Transactional
    public AddressResponse add(Long customerId, AddressRequest req) {
        Customer c = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
        if (Boolean.TRUE.equals(req.getIsDefault())) {
            if ("BILLING".equals(req.getAddressType()) || "BOTH".equals(req.getAddressType())) clearDefaults(customerId, "BILLING");
            if ("SHIPPING".equals(req.getAddressType()) || "BOTH".equals(req.getAddressType())) clearDefaults(customerId, "SHIPPING");
        }
        CustomerAddress a = new CustomerAddress();
        a.setCustomer(c);
        a.setAddressName(req.getAddressName());
        a.setAddressType(req.getAddressType());
        a.setAddressLine1(req.getAddressLine1());
        a.setAddressLine2(req.getAddressLine2());
        a.setCity(req.getCity());
        a.setState(req.getState());
        a.setCountry(req.getCountry());
        a.setPostalCode(req.getPostalCode());
        a.setIsDefault(req.getIsDefault());
        return CustomerMapper.toAddress(addressRepo.save(a));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> list(Long customerId, String addressType, boolean activeOnly) {
        return addressRepo.findByCustomerIdAndIsActive(customerId, activeOnly).stream()
                .filter(a -> addressType == null || a.getAddressType().equals(addressType) || "BOTH".equals(a.getAddressType()))
                .map(CustomerMapper::toAddress).toList();
    }

    @Transactional
    public AddressResponse update(Long customerId, Long addressId, AddressRequest req) {
        CustomerAddress a = addressRepo.findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));
        if (Boolean.TRUE.equals(req.getIsDefault())) {
            if ("BILLING".equals(req.getAddressType()) || "BOTH".equals(req.getAddressType())) clearDefaults(customerId, "BILLING");
            if ("SHIPPING".equals(req.getAddressType()) || "BOTH".equals(req.getAddressType())) clearDefaults(customerId, "SHIPPING");
        }
        a.setAddressName(req.getAddressName());
        a.setAddressType(req.getAddressType());
        a.setAddressLine1(req.getAddressLine1());
        a.setAddressLine2(req.getAddressLine2());
        a.setCity(req.getCity());
        a.setState(req.getState());
        a.setCountry(req.getCountry());
        a.setPostalCode(req.getPostalCode());
        a.setIsDefault(req.getIsDefault());
        return CustomerMapper.toAddress(addressRepo.save(a));
    }

    @Transactional
    public AddressResponse setDefault(Long customerId, Long addressId, String targetType) {
        CustomerAddress a = addressRepo.findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));
        if ("BILLING".equals(targetType) && !("BILLING".equals(a.getAddressType()) || "BOTH".equals(a.getAddressType()))) {
            throw new BusinessRuleException("Address is not a billing address");
        }
        if ("SHIPPING".equals(targetType) && !("SHIPPING".equals(a.getAddressType()) || "BOTH".equals(a.getAddressType()))) {
            throw new BusinessRuleException("Address is not a shipping address");
        }
        clearDefaults(customerId, targetType);
        a.setIsDefault(true);
        return CustomerMapper.toAddress(addressRepo.save(a));
    }

    @Transactional
    public void deactivate(Long customerId, Long addressId) {
        CustomerAddress a = addressRepo.findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));
        if (branchRepo.existsByAddressIdAndIsActiveTrue(addressId)) {
            throw new BusinessRuleException("Address is referenced by an active branch");
        }
        a.setIsActive(false);
        a.setIsDefault(false);
        addressRepo.save(a);
    }
}