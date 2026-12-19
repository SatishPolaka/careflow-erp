package com.careflow.product.domain.repository;

import com.careflow.product.domain.entity.UnitOfMeasure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasure, Long> {
    List<UnitOfMeasure> findByIsActiveTrueOrderByUomNameAsc();
}
