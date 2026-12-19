package com.careflow.inventory.service;

import com.careflow.inventory.client.ProductClient;
import com.careflow.inventory.client.dto.ProductClientDto;
import com.careflow.inventory.common.PageResponse;
import com.careflow.inventory.common.exception.BusinessRuleException;
import com.careflow.inventory.common.exception.ResourceNotFoundException;
import com.careflow.inventory.domain.entity.InventoryTransaction;
import com.careflow.inventory.domain.entity.StockBalance;
import com.careflow.inventory.domain.entity.Warehouse;
import com.careflow.inventory.domain.repository.InventoryTransactionRepository;
import com.careflow.inventory.domain.repository.StockBalanceRepository;
import com.careflow.inventory.domain.repository.WarehouseRepository;
import com.careflow.inventory.dto.request.AdjustmentRequest;
import com.careflow.inventory.dto.request.OpeningStockRequest;
import com.careflow.inventory.dto.response.InventorySummaryResponse;
import com.careflow.inventory.dto.response.InventoryTransactionResponse;
import com.careflow.inventory.dto.response.StockBalanceResponse;
import com.careflow.inventory.mapper.InventoryMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class InventoryService {
    private final StockBalanceRepository stockRepo;
    private final WarehouseRepository warehouseRepo;
    private final InventoryTransactionRepository txRepo;
    private final ProductClient productClient;

    public InventoryService(StockBalanceRepository stockRepo, WarehouseRepository warehouseRepo,
                            InventoryTransactionRepository txRepo, ProductClient productClient) {
        this.stockRepo = stockRepo;
        this.warehouseRepo = warehouseRepo;
        this.txRepo = txRepo;
        this.productClient = productClient;
    }

    @Transactional(readOnly = true)
    public PageResponse<StockBalanceResponse> listStock(String search, Long warehouseId,
                                                        boolean lowStockOnly, Pageable pageable) {
        Page<StockBalance> page = stockRepo.search(search, warehouseId, lowStockOnly, pageable);
        return new PageResponse<>(page.map(InventoryMapper::toStock));
    }

    @Transactional(readOnly = true)
    public StockBalanceResponse getStockRow(Long productId, Long warehouseId) {
        StockBalance s = stockRepo.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock row not found for product " + productId + " in warehouse " + warehouseId));
        return InventoryMapper.toStock(s);
    }

    @Transactional
    public StockBalanceResponse recordOpening(OpeningStockRequest req) {
        Warehouse w = warehouseRepo.findById(req.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + req.getWarehouseId()));
        if (!Boolean.TRUE.equals(w.getIsActive()))
            throw new BusinessRuleException("Warehouse is not active: " + w.getId());

        ProductClientDto p = productClient.getProduct(req.getProductId());
        if (!"ACTIVE".equalsIgnoreCase(p.productStatus()))
            throw new BusinessRuleException("Product is not active: " + p.id());

        StockBalance s = stockRepo.findByProductIdAndWarehouseId(p.id(), w.getId()).orElseGet(StockBalance::new);
        s.setProductId(p.id());
        s.setProductCode(p.productCode());
        s.setProductName(p.productName());
        s.setUomCode(p.uom() != null ? p.uom().uomCode() : null);
        s.setWarehouse(w);
        s.setQuantityOnHand(req.getQuantity());
        s.setReorderLevel(req.getReorderLevel() != null ? req.getReorderLevel() : 0);
        s.setUpdatedAt(OffsetDateTime.now());
        StockBalance saved = stockRepo.save(s);

        InventoryTransaction tx = new InventoryTransaction();
        tx.setProductId(saved.getProductId());
        tx.setProductCode(saved.getProductCode());
        tx.setProductName(saved.getProductName());
        tx.setWarehouseId(w.getId());
        tx.setWarehouseCode(w.getWarehouseCode());
        tx.setTransactionType("OPENING");
        tx.setQuantityDelta(saved.getQuantityOnHand());
        tx.setQuantityAfter(saved.getQuantityOnHand());
        tx.setRemarks(req.getRemarks());
        tx.setCreatedBy(req.getCreatedBy());
        txRepo.save(tx);

        return InventoryMapper.toStock(saved);
    }

    @Transactional
    public StockBalanceResponse adjust(AdjustmentRequest req) {
        if (req.getDelta() == null || req.getDelta() == 0)
            throw new BusinessRuleException("Delta must be non-zero");

        Warehouse w = warehouseRepo.findById(req.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + req.getWarehouseId()));
        if (!Boolean.TRUE.equals(w.getIsActive()))
            throw new BusinessRuleException("Warehouse is not active: " + w.getId());

        StockBalance s = stockRepo.findByProductIdAndWarehouseId(req.getProductId(), req.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock row not found for product " + req.getProductId() + " in warehouse " + req.getWarehouseId()));

        int newQty = s.getQuantityOnHand() + req.getDelta();
        if (newQty < 0)
            throw new BusinessRuleException("Adjustment would make stock negative: current "
                    + s.getQuantityOnHand() + ", delta " + req.getDelta());

        s.setQuantityOnHand(newQty);
        s.setUpdatedAt(OffsetDateTime.now());
        StockBalance saved = stockRepo.save(s);

        InventoryTransaction tx = new InventoryTransaction();
        tx.setProductId(saved.getProductId());
        tx.setProductCode(saved.getProductCode());
        tx.setProductName(saved.getProductName());
        tx.setWarehouseId(w.getId());
        tx.setWarehouseCode(w.getWarehouseCode());
        tx.setTransactionType(req.getDelta() > 0 ? "ADJUSTMENT_IN" : "ADJUSTMENT_OUT");
        tx.setQuantityDelta(req.getDelta());
        tx.setQuantityAfter(newQty);
        tx.setRemarks(req.getRemarks());
        tx.setCreatedBy(req.getCreatedBy());
        txRepo.save(tx);

        return InventoryMapper.toStock(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryTransactionResponse> listTransactions(Long productId, Long warehouseId,
                                                                      String type, Pageable pageable) {
        Page<InventoryTransaction> page;
        if (productId != null) page = txRepo.findByProductId(productId, pageable);
        else if (warehouseId != null) page = txRepo.findByWarehouseId(warehouseId, pageable);
        else if (type != null) page = txRepo.findByTransactionType(type, pageable);
        else page = txRepo.findAll(pageable);
        return new PageResponse<>(page.map(InventoryMapper::toTx));
    }

    @Transactional(readOnly = true)
    public InventorySummaryResponse summary() {
        List<StockBalance> all = stockRepo.findAll();
        long totalQty = all.stream().mapToLong(StockBalance::getQuantityOnHand).sum();
        long low = all.stream().filter(s -> s.getQuantityOnHand() <= s.getReorderLevel()).count();
        long warehouses = warehouseRepo.count();
        return new InventorySummaryResponse(all.size(), totalQty, low, warehouses);
    }
}