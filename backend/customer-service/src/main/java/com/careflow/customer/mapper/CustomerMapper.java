package com.careflow.customer.mapper;

import com.careflow.customer.domain.entity.*;
import com.careflow.customer.dto.response.*;

public class CustomerMapper {
    public static CustomerTypeResponse toType(CustomerType t) {
        return new CustomerTypeResponse(t.getId(), t.getTypeCode(), t.getTypeName());
    }
    public static CurrencyResponse toCurrency(Currency c) {
        return new CurrencyResponse(c.getId(), c.getCurrencyCode(), c.getCurrencyName(), c.getCurrencySymbol(), c.getDecimalPlaces());
    }
    public static ContactResponse toContact(CustomerContact c) {
        return new ContactResponse(c.getId(), c.getContactName(), c.getDesignation(), c.getDepartment(),
                c.getEmail(), c.getPhone(), c.getContactType(), c.getIsPrimary(), c.getIsActive());
    }
    public static AddressResponse toAddress(CustomerAddress a) {
        return new AddressResponse(a.getId(), a.getAddressName(), a.getAddressType(), a.getAddressLine1(), a.getAddressLine2(),
                a.getCity(), a.getState(), a.getCountry(), a.getPostalCode(), a.getIsDefault(), a.getIsActive());
    }
    public static BranchResponse toBranch(CustomerBranch b) {
        return new BranchResponse(b.getId(), b.getBranchCode(), b.getBranchName(), b.getBranchManager(),
                b.getPhone(), b.getEmail(), b.getAddress() != null ? b.getAddress().getId() : null, b.getIsActive());
    }
    public static CustomerSummaryResponse toSummary(Customer c) {
        return new CustomerSummaryResponse(c.getId(), c.getCustomerNumber(), c.getCustomerName(),
                toType(c.getCustomerType()), toCurrency(c.getCurrency()),
                c.getPrimaryEmail(), c.getPrimaryPhone(), c.getAccountStatus());
    }
    public static CustomerResponse toDetail(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getCustomerNumber(), c.getCustomerName(),
                toType(c.getCustomerType()), toCurrency(c.getCurrency()),
                c.getRegistrationNumber(), c.getTaxIdentificationNumber(),
                c.getPrimaryEmail(), c.getPrimaryPhone(), c.getWebsite(),
                c.getPaymentTerms(), c.getCreditLimit(), c.getAccountStatus(),
                c.getCreatedAt(), c.getUpdatedAt(),
                c.getContacts().stream().map(CustomerMapper::toContact).toList(),
                c.getAddresses().stream().map(CustomerMapper::toAddress).toList(),
                c.getBranches().stream().map(CustomerMapper::toBranch).toList()
        );
    }
}