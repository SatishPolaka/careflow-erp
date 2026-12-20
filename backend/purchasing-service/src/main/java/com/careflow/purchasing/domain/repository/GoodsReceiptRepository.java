package com.careflow.purchasing.domain.repository;

import com.careflow.purchasing.domain.entity.GoodsReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, Long> {
    List<GoodsReceipt> findByPurchaseOrderIdOrderByCreatedAtDesc(Long purchaseOrderId);

    @Query(value = "SELECT purchasing_mgmt.next_gr_number()", nativeQuery = true)
    String nextGrNumber();
}