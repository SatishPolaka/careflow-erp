package com.careflow.customer.service;

import com.careflow.customer.common.PageResponse;
import com.careflow.customer.common.exception.*;
import com.careflow.customer.domain.entity.*;
import com.careflow.customer.domain.repository.*;
import com.careflow.customer.dto.request.*;
import com.careflow.customer.dto.response.*;
import com.careflow.customer.mapper.CustomerMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepo;
    private final CustomerTypeRepository typeRepo;
    private final CurrencyRepository currencyRepo;

    public CustomerService(CustomerRepository customerRepo, CustomerTypeRepository typeRepo, CurrencyRepository currencyRepo) {
        this.customerRepo = customerRepo;
        this.typeRepo = typeRepo;
        this.currencyRepo = currencyRepo;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        CustomerType type = typeRepo.findById(req.getCustomerTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer type not found: " + req.getCustomerTypeId()));
        Currency currency = currencyRepo.findById(req.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found: " + req.getCurrencyId()));

        Customer c = new Customer();
        c.setCustomerNumber(customerRepo.nextCustomerNumber());
        c.setCustomerName(req.getCustomerName());
        c.setCustomerType(type);
        c.setCurrency(currency);
        c.setRegistrationNumber(req.getRegistrationNumber());
        c.setTaxIdentificationNumber(req.getTaxIdentificationNumber());
        c.setPrimaryEmail(req.getPrimaryEmail());
        c.setPrimaryPhone(req.getPrimaryPhone());
        c.setWebsite(req.getWebsite());
        c.setPaymentTerms(req.getPaymentTerms());
        c.setCreditLimit(req.getCreditLimit());
        c.setCreatedBy(req.getCreatedBy());
        c.setAccountStatus("ACTIVE");

        Customer saved = customerRepo.save(c);
        return CustomerMapper.toDetail(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        Customer c = customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        return CustomerMapper.toDetail(c);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getByNumber(String number) {
        Customer c = customerRepo.findByCustomerNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + number));
        return CustomerMapper.toDetail(c);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerSummaryResponse> list(String search, String status, Long customerTypeId, Long currencyId, Pageable pageable) {
        Page<Customer> page = customerRepo.search(search, status, customerTypeId, currencyId, pageable);
        return new PageResponse<>(page.map(CustomerMapper::toSummary));
    }

    @Transactional
    public CustomerResponse update(Long id, UpdateCustomerRequest req) {
        Customer c = customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        CustomerType type = typeRepo.findById(req.getCustomerTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer type not found"));
        Currency currency = currencyRepo.findById(req.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));

        if ("INACTIVE".equals(c.getAccountStatus()) && req.getCreditLimit() != null
                && req.getCreditLimit().compareTo(c.getCreditLimit()) > 0) {
            throw new BusinessRuleException("Inactive customer credit limit cannot be increased");
        }

        c.setCustomerName(req.getCustomerName());
        c.setCustomerType(type);
        c.setCurrency(currency);
        c.setRegistrationNumber(req.getRegistrationNumber());
        c.setTaxIdentificationNumber(req.getTaxIdentificationNumber());
        c.setPrimaryEmail(req.getPrimaryEmail());
        c.setPrimaryPhone(req.getPrimaryPhone());
        c.setWebsite(req.getWebsite());
        c.setPaymentTerms(req.getPaymentTerms());
        if (req.getCreditLimit() != null) c.setCreditLimit(req.getCreditLimit());
        return CustomerMapper.toDetail(customerRepo.save(c));
    }

    @Transactional
    public CustomerResponse changeStatus(Long id, ChangeStatusRequest req) {
        Customer c = customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        c.setAccountStatus(req.getAccountStatus());
        return CustomerMapper.toDetail(customerRepo.save(c));
    }
}