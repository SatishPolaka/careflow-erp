package com.careflow.customer.domain.repository;

import com.careflow.customer.domain.entity.CustomerContact;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CustomerContactRepository extends JpaRepository<CustomerContact, Long> {
    List<CustomerContact> findByCustomerIdAndIsActive(Long customerId, Boolean isActive);
    Optional<CustomerContact> findByIdAndCustomerId(Long id, Long customerId);
    Optional<CustomerContact> findByCustomerIdAndIsPrimaryTrue(Long customerId);
}