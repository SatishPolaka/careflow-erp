package com.careflow.customer.service;

import com.careflow.customer.common.exception.ResourceNotFoundException;
import com.careflow.customer.domain.entity.*;
import com.careflow.customer.domain.repository.*;
import com.careflow.customer.dto.request.ContactRequest;
import com.careflow.customer.dto.response.ContactResponse;
import com.careflow.customer.mapper.CustomerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ContactService {
    private final CustomerRepository customerRepo;
    private final CustomerContactRepository contactRepo;

    public ContactService(CustomerRepository customerRepo, CustomerContactRepository contactRepo) {
        this.customerRepo = customerRepo;
        this.contactRepo = contactRepo;
    }

    @Transactional
    public ContactResponse add(Long customerId, ContactRequest req) {
        Customer c = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
        if (Boolean.TRUE.equals(req.getIsPrimary())) {
            contactRepo.findByCustomerIdAndIsPrimaryTrue(customerId).ifPresent(p -> {
                p.setIsPrimary(false);
                contactRepo.save(p);
            });
        }
        CustomerContact ct = new CustomerContact();
        ct.setCustomer(c);
        ct.setContactName(req.getContactName());
        ct.setDesignation(req.getDesignation());
        ct.setDepartment(req.getDepartment());
        ct.setEmail(req.getEmail());
        ct.setPhone(req.getPhone());
        ct.setContactType(req.getContactType());
        ct.setIsPrimary(req.getIsPrimary());
        return CustomerMapper.toContact(contactRepo.save(ct));
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> list(Long customerId, boolean activeOnly) {
        return contactRepo.findByCustomerIdAndIsActive(customerId, activeOnly)
                .stream().map(CustomerMapper::toContact).toList();
    }

    @Transactional
    public ContactResponse update(Long customerId, Long contactId, ContactRequest req) {
        CustomerContact ct = contactRepo.findByIdAndCustomerId(contactId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found: " + contactId));
        if (Boolean.TRUE.equals(req.getIsPrimary()) && !Boolean.TRUE.equals(ct.getIsPrimary())) {
            contactRepo.findByCustomerIdAndIsPrimaryTrue(customerId).ifPresent(p -> {
                p.setIsPrimary(false);
                contactRepo.save(p);
            });
        }
        ct.setContactName(req.getContactName());
        ct.setDesignation(req.getDesignation());
        ct.setDepartment(req.getDepartment());
        ct.setEmail(req.getEmail());
        ct.setPhone(req.getPhone());
        ct.setContactType(req.getContactType());
        ct.setIsPrimary(req.getIsPrimary());
        return CustomerMapper.toContact(contactRepo.save(ct));
    }

    @Transactional
    public ContactResponse setPrimary(Long customerId, Long contactId) {
        CustomerContact ct = contactRepo.findByIdAndCustomerId(contactId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found: " + contactId));
        contactRepo.findByCustomerIdAndIsPrimaryTrue(customerId).ifPresent(p -> {
            p.setIsPrimary(false);
            contactRepo.save(p);
        });
        ct.setIsPrimary(true);
        return CustomerMapper.toContact(contactRepo.save(ct));
    }

    @Transactional
    public void deactivate(Long customerId, Long contactId) {
        CustomerContact ct = contactRepo.findByIdAndCustomerId(contactId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found: " + contactId));
        ct.setIsActive(false);
        ct.setIsPrimary(false);
        contactRepo.save(ct);
    }
}