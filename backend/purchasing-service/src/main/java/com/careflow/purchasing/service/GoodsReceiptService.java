package com.careflow.purchasing.service;

import com.careflow.purchasing.client.InventoryClient;
import com.careflow.purchasing.client.dto.WarehouseClientDto;
import com.careflow.purchasing.common.exception.BusinessRuleException;
import com.careflow.purchasing.common.exception.ConflictException;
import com.careflow.purchasing.common.exception.ResourceNotFoundException;
import com.careflow.purchasing.domain.entity.*;
import com.careflow.purchasing.domain.repository.*;
import com.careflow.purchasing.dto.request.CreateReceiptRequest;
import com.careflow.purchasing.dto.request.ReceiptItemRequest;
import com.careflow.purchasing.dto.response.ReceiptResponse;
import com.careflow.purchasing.mapper.PurchasingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GoodsReceiptService {
    private final PurchaseOrderRepository poRepo;
    private final GoodsReceiptRepository grRepo;
    private final InventoryClient inventoryClient;

    public GoodsReceiptService(PurchaseOrderRepository poRepo, GoodsReceiptRepository grRepo, InventoryClient inventoryClient) {
        this.poRepo = poRepo;
        this.grRepo = grRepo;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public ReceiptResponse record(Long poId, CreateReceiptRequest req) {
        PurchaseOrder po = poRepo.findById(poId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + poId));

        if (!List.of("ORDERED", "PARTIALLY_RECEIVED").contains(po.getStatus()))
            throw new ConflictException("Cannot receive goods for PO in status " + po.getStatus());

        WarehouseClientDto wh = inventoryClient.getWarehouse(req.getWarehouseId());
        if (!Boolean.TRUE.equals(wh.isActive()))
            throw new BusinessRuleException("Warehouse is not active: " + wh.id());

        Map<Long, PurchaseOrderItem> itemById = new HashMap<>();
        for (PurchaseOrderItem i : po.getItems()) itemById.put(i.getId(), i);

        GoodsReceipt gr = new GoodsReceipt();
        gr.setGrNumber(grRepo.nextGrNumber());
        gr.setPurchaseOrderId(po.getId());
        gr.setPoNumber(po.getPoNumber());
        gr.setWarehouseId(wh.id());
        gr.setWarehouseCode(wh.warehouseCode());
        gr.setReceivedDate(req.getReceivedDate());
        gr.setRemarks(req.getRemarks());
        gr.setCreatedBy(req.getCreatedBy());

        for (ReceiptItemRequest ri : req.getItems()) {
            PurchaseOrderItem poi = itemById.get(ri.getPurchaseOrderItemId());
            if (poi == null) throw new ResourceNotFoundException("PO item not found: " + ri.getPurchaseOrderItemId());

            int remaining = poi.getQuantityOrdered() - poi.getQuantityReceived();
            if (ri.getQuantityReceived() > remaining)
                throw new BusinessRuleException("Receive exceeds ordered quantity for " + poi.getProductCode());

            GoodsReceiptItem gri = new GoodsReceiptItem();
            gri.setGoodsReceipt(gr);
            gri.setPurchaseOrderItemId(poi.getId());
            gri.setProductId(poi.getProductId());
            gri.setProductCode(poi.getProductCode());
            gri.setProductName(poi.getProductName());
            gri.setQuantityReceived(ri.getQuantityReceived());
            gr.getItems().add(gri);

            boolean exists = inventoryClient.stockRowExists(poi.getProductId(), wh.id());
            if (exists) {
                inventoryClient.addStock(poi.getProductId(), wh.id(), ri.getQuantityReceived(),
                        "Receipt for " + po.getPoNumber(), req.getCreatedBy());
            } else {
                inventoryClient.createOpeningStock(poi.getProductId(), wh.id(), ri.getQuantityReceived(),
                        "Receipt for " + po.getPoNumber(), req.getCreatedBy());
            }

            poi.setQuantityReceived(poi.getQuantityReceived() + ri.getQuantityReceived());
        }

        boolean allReceived = po.getItems().stream()
                .allMatch(i -> i.getQuantityReceived() >= i.getQuantityOrdered());
        String newStatus = allReceived ? "RECEIVED" : "PARTIALLY_RECEIVED";
        if (!newStatus.equals(po.getStatus())) {
            String from = po.getStatus();
            po.setStatus(newStatus);
            PoStatusHistory h = new PoStatusHistory();
            h.setPurchaseOrder(po);
            h.setFromStatus(from);
            h.setToStatus(newStatus);
            h.setRemarks("Goods receipt " + gr.getGrNumber());
            h.setChangedBy(req.getCreatedBy());
            po.getStatusHistory().add(h);
        }
        poRepo.save(po);

        return PurchasingMapper.toReceipt(grRepo.save(gr));
    }

    @Transactional(readOnly = true)
    public List<ReceiptResponse> listForPo(Long poId) {
        if (!poRepo.existsById(poId))
            throw new ResourceNotFoundException("Purchase order not found: " + poId);
        return grRepo.findByPurchaseOrderIdOrderByCreatedAtDesc(poId)
                .stream().map(PurchasingMapper::toReceipt).toList();
    }
}