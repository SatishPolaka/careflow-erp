package com.careflow.customer.service;

import com.careflow.customer.domain.repository.*;
import com.careflow.customer.dto.response.*;
import com.careflow.customer.mapper.CustomerMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LookupService {
    private final CustomerTypeRepository typeRepo;
    private final CurrencyRepository currencyRepo;
    private final SystemSettingRepository settingRepo;

    public LookupService(CustomerTypeRepository typeRepo, CurrencyRepository currencyRepo, SystemSettingRepository settingRepo) {
        this.typeRepo = typeRepo;
        this.currencyRepo = currencyRepo;
        this.settingRepo = settingRepo;
    }

    public List<CustomerTypeResponse> customerTypes() {
        return typeRepo.findByIsActiveTrueOrderByIdAsc().stream().map(CustomerMapper::toType).toList();
    }

    public List<CurrencyResponse> currencies() {
        return currencyRepo.findByIsActiveTrueOrderByCurrencyCodeAsc().stream().map(CustomerMapper::toCurrency).toList();
    }

    public SystemSettingsResponse systemSettings() {
        String base = settingRepo.findBySettingKey("BASE_CURRENCY").map(s -> s.getSettingValue()).orElse("INR");
        String org = settingRepo.findBySettingKey("ORGANISATION_NAME").map(s -> s.getSettingValue()).orElse("CareFlow ERP");
        String country = settingRepo.findBySettingKey("DEFAULT_COUNTRY").map(s -> s.getSettingValue()).orElse("India");
        return new SystemSettingsResponse(base, org, country);
    }
}