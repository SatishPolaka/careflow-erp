package com.careflow.contract.domain.repository;

import com.careflow.contract.domain.entity.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    Optional<Contract> findByContractNumber(String contractNumber);

    @Query("""
        SELECT c FROM Contract c
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(c.contractNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(c.contractName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(c.customerName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR c.status = :status)
          AND (:customerId IS NULL OR c.customerId = :customerId)
          AND (:activeOn IS NULL OR (c.startDate <= :activeOn AND c.endDate >= :activeOn))
    """)
    Page<Contract> search(@Param("search") String search,
                          @Param("status") String status,
                          @Param("customerId") Long customerId,
                          @Param("activeOn") LocalDate activeOn,
                          Pageable pageable);

    @Query(value = "SELECT contract_mgmt.next_contract_number()", nativeQuery = true)
    String nextContractNumber();

    long countByStatus(String status);
}