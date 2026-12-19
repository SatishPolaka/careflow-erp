package com.careflow.inventory.service;

import com.careflow.inventory.common.exception.ResourceNotFoundException;
import com.careflow.inventory.domain.entity.Warehouse;
import com.careflow.inventory.domain.repository.WarehouseRepository;
import com.careflow.inventory.dto.request.ChangeWarehouseStatusRequest;
import com.careflow.inventory.dto.request.CreateWarehouseRequest;
import com.careflow.inventory.dto.response.WarehouseResponse;
import com.careflow.inventory.mapper.InventoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseService {
    private final WarehouseRepository repo;
    public WarehouseService(WarehouseRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> list(boolean activeOnly) {
        return repo.findAll().stream()
                .filter(w -> !activeOnly || Boolean.TRUE.equals(w.getIsActive()))
                .map(InventoryMapper::toWarehouse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getById(Long id) {
        Warehouse w = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
        return InventoryMapper.toWarehouse(w);
    }

    @Transactional
    public WarehouseResponse create(CreateWarehouseRequest req) {
        Warehouse w = new Warehouse();
        w.setWarehouseCode(repo.nextWarehouseCode());
        w.setWarehouseName(req.getWarehouseName());
        w.setCity(req.getCity());
        w.setState(req.getState());
        w.setCountry(req.getCountry());
        w.setIsActive(true);
        return InventoryMapper.toWarehouse(repo.save(w));
    }

    @Transactional
    public WarehouseResponse changeStatus(Long id, ChangeWarehouseStatusRequest req) {
        Warehouse w = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
        w.setIsActive(req.getIsActive());
        return InventoryMapper.toWarehouse(repo.save(w));
    }
}