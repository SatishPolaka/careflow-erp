package com.careflow.inventory.mapper;

import com.careflow.inventory.domain.entity.*;
import com.careflow.inventory.dto.response.*;

public class InventoryMapper {
    public static WarehouseResponse toWarehouse(Warehouse w) {
        return new WarehouseResponse(w.getId(), w.getWarehouseCode(), w.getWarehouseName(),
                w.getCity(), w.getState(), w.getCountry(), w.getIsActive());
    }
    public static WarehouseResponse toWarehouseBrief(Warehouse w) {
        return new WarehouseResponse(w.getId(), w.getWarehouseCode(), w.getWarehouseName(),
                null, null, null, w.getIsActive());
    }
    public static StockBalanceResponse toStock(StockBalance s) {
        boolean low = s.getQuantityOnHand() != null && s.getReorderLevel() != null
                && s.getQuantityOnHand() <= s.getReorderLevel();
        return new StockBalanceResponse(
                s.getId(), s.getProductId(), s.getProductCode(), s.getProductName(), s.getUomCode(),
                toWarehouseBrief(s.getWarehouse()),
                s.getQuantityOnHand(), s.getReorderLevel(), low, s.getUpdatedAt()
        );
    }
    public static InventoryTransactionResponse toTx(InventoryTransaction t) {
        return new InventoryTransactionResponse(
                t.getId(), t.getProductId(), t.getProductCode(), t.getProductName(),
                t.getWarehouseId(), t.getWarehouseCode(),
                t.getTransactionType(), t.getQuantityDelta(), t.getQuantityAfter(),
                t.getReferenceType(), t.getReferenceId(), t.getRemarks(),
                t.getCreatedAt(), t.getCreatedBy()
        );
    }
}