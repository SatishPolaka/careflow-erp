package com.careflow.purchasing.domain.repository;

import com.careflow.purchasing.domain.entity.GoodsReceiptItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoodsReceiptItemRepository extends JpaRepository<GoodsReceiptItem, Long> {}