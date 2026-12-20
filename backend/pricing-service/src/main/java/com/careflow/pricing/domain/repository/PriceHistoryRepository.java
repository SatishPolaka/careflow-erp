package com.careflow.pricing.domain.repository;

import com.careflow.pricing.domain.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    List<PriceHistory> findByPriceRuleIdOrderByChangedAtDesc(Long priceRuleId);
}