package com.careflow.customer.domain.repository;

import com.careflow.customer.domain.entity.CustomerBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CustomerBranchRepository extends JpaRepository<CustomerBranch, Long> {
    List<CustomerBranch> findByCustomerIdAndIsActive(Long customerId, Boolean isActive);
    Optional<CustomerBranch> findByIdAndCustomerId(Long id, Long customerId);
    boolean existsByAddressIdAndIsActiveTrue(Long addressId);
    boolean existsByCustomerIdAndBranchCode(Long customerId, String branchCode);
}