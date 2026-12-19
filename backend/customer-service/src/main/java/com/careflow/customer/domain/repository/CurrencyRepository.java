package com.careflow.customer.domain.repository;

import com.careflow.customer.domain.entity.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    List<Currency> findByIsActiveTrueOrderByCurrencyCodeAsc();
}