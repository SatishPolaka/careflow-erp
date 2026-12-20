package com.careflow.purchasing.domain.repository;

import com.careflow.purchasing.domain.entity.PurchaseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, Long> {}