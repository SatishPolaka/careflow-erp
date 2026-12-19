package com.careflow.customer.domain.repository;

import com.careflow.customer.domain.entity.CustomerType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerTypeRepository extends JpaRepository<CustomerType, Long> {
    List<CustomerType> findByIsActiveTrueOrderByIdAsc();
}