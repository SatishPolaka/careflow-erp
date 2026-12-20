package com.careflow.pricing.service;

import com.careflow.pricing.common.exception.ResourceNotFoundException;
import com.careflow.pricing.domain.entity.PriceBook;
import com.careflow.pricing.domain.repository.PriceBookRepository;
import com.careflow.pricing.dto.request.ChangeStatusRequest;
import com.careflow.pricing.dto.request.CreatePriceBookRequest;
import com.careflow.pricing.dto.response.PriceBookResponse;
import com.careflow.pricing.mapper.PricingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PriceBookService {
    private final PriceBookRepository repo;
    public PriceBookService(PriceBookRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<PriceBookResponse> list(boolean activeOnly) {
        return repo.findAll().stream()
                .filter(b -> !activeOnly || Boolean.TRUE.equals(b.getIsActive()))
                .map(PricingMapper::toBook)
                .toList();
    }

    @Transactional(readOnly = true)
    public PriceBookResponse getById(Long id) {
        PriceBook b = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Price book not found: " + id));
        return PricingMapper.toBook(b);
    }

    @Transactional
    public PriceBookResponse create(CreatePriceBookRequest req) {
        boolean makeDefault = Boolean.TRUE.equals(req.getIsDefault());
        if (makeDefault) {
            repo.findFirstByIsDefaultTrue().ifPresent(old -> {
                old.setIsDefault(false);
                repo.save(old);
            });
        }
        PriceBook b = new PriceBook();
        b.setBookCode(repo.nextPriceBookCode());
        b.setBookName(req.getBookName());
        b.setDescription(req.getDescription());
        b.setIsDefault(makeDefault);
        b.setIsActive(true);
        return PricingMapper.toBook(repo.save(b));
    }

    @Transactional
    public PriceBookResponse changeStatus(Long id, ChangeStatusRequest req) {
        PriceBook b = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Price book not found: " + id));
        b.setIsActive(req.getIsActive());
        return PricingMapper.toBook(repo.save(b));
    }
}