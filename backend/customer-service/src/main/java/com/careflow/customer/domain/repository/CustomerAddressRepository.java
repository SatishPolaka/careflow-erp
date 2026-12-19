package com.careflow.customer.domain.repository;

import com.careflow.customer.domain.entity.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {
    List<CustomerAddress> findByCustomerIdAndIsActive(Long customerId, Boolean isActive);
    Optional<CustomerAddress> findByIdAndCustomerId(Long id, Long customerId);
    List<CustomerAddress> findByCustomerIdAndIsDefaultTrue(Long customerId);
}