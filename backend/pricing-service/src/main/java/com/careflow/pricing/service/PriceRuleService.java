package com.careflow.pricing.service;

import com.careflow.pricing.client.ProductClient;
import com.careflow.pricing.client.dto.ProductClientDto;
import com.careflow.pricing.common.PageResponse;
import com.careflow.pricing.common.exception.BusinessRuleException;
import com.careflow.pricing.common.exception.ConflictException;
import com.careflow.pricing.common.exception.ResourceNotFoundException;
import com.careflow.pricing.domain.entity.*;
import com.careflow.pricing.domain.repository.*;
import com.careflow.pricing.dto.request.ChangeStatusRequest;
import com.careflow.pricing.dto.request.PriceRuleRequest;
import com.careflow.pricing.dto.response.*;
import com.careflow.pricing.mapper.PricingMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class PriceRuleService {

    private final PriceRuleRepository ruleRepo;
    private final PriceBookRepository bookRepo;
    private final PriceHistoryRepository historyRepo;
    private final ProductClient productClient;

    public PriceRuleService(PriceRuleRepository ruleRepo, PriceBookRepository bookRepo,
                            PriceHistoryRepository historyRepo, ProductClient productClient) {
        this.ruleRepo = ruleRepo;
        this.bookRepo = bookRepo;
        this.historyRepo = historyRepo;
        this.productClient = productClient;
    }

    @Transactional
    public PriceRuleResponse create(PriceRuleRequest req) {
        validateDates(req.getEffectiveFrom(), req.getEffectiveTo());
        PriceBook book = bookRepo.findById(req.getPriceBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Price book not found: " + req.getPriceBookId()));
        if (!Boolean.TRUE.equals(book.getIsActive()))
            throw new BusinessRuleException("Price book is not active: " + book.getId());

        ProductClientDto prod = productClient.getProduct(req.getProductId());
        if (!"ACTIVE".equalsIgnoreCase(prod.productStatus()))
            throw new BusinessRuleException("Product is not active: " + prod.id());

        checkDuplicate(book.getId(), prod.id(), req.getCustomerId(), null);

        PriceRule rule = new PriceRule();
        rule.setRuleCode(ruleRepo.nextPriceRuleCode());
        rule.setPriceBook(book);
        rule.setProductId(prod.id());
        rule.setProductCode(prod.productCode());
        rule.setProductName(prod.productName());
        rule.setCustomerId(req.getCustomerId());
        rule.setUnitPrice(req.getUnitPrice());
        rule.setDiscountPercentage(req.getDiscountPercentage() != null ? req.getDiscountPercentage() : BigDecimal.ZERO);
        rule.setEffectiveFrom(req.getEffectiveFrom());
        rule.setEffectiveTo(req.getEffectiveTo());
        rule.setIsActive(true);

        PriceRule saved = ruleRepo.save(rule);
        writeHistory(saved, null, null, req.getChangedBy(), "Rule created");
        return PricingMapper.toRule(saved);
    }

    @Transactional(readOnly = true)
    public PriceRuleResponse getById(Long id) {
        return PricingMapper.toRule(ruleRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Price rule not found: " + id)));
    }

    @Transactional(readOnly = true)
    public PriceRuleResponse getByCode(String ruleCode) {
        return PricingMapper.toRule(ruleRepo.findByRuleCode(ruleCode)
                .orElseThrow(() -> new ResourceNotFoundException("Price rule not found: " + ruleCode)));
    }

    @Transactional(readOnly = true)
    public PageResponse<PriceRuleResponse> list(String search, Long priceBookId, Long customerId,
                                                boolean activeOnly, LocalDate effectiveOn, Pageable pageable) {
        Page<PriceRule> page = ruleRepo.search(search, priceBookId, customerId, activeOnly, effectiveOn, pageable);
        return new PageResponse<>(page.map(PricingMapper::toRule));
    }

    @Transactional
    public PriceRuleResponse update(Long id, PriceRuleRequest req) {
        validateDates(req.getEffectiveFrom(), req.getEffectiveTo());
        PriceRule rule = ruleRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Price rule not found: " + id));

        PriceBook book = bookRepo.findById(req.getPriceBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Price book not found"));
        if (!Boolean.TRUE.equals(book.getIsActive()))
            throw new BusinessRuleException("Price book is not active");

        ProductClientDto prod = productClient.getProduct(req.getProductId());
        if (!"ACTIVE".equalsIgnoreCase(prod.productStatus()))
            throw new BusinessRuleException("Product is not active");

        checkDuplicate(book.getId(), prod.id(), req.getCustomerId(), rule.getId());

        BigDecimal oldPrice = rule.getUnitPrice();
        BigDecimal oldDiscount = rule.getDiscountPercentage();

        rule.setPriceBook(book);
        rule.setProductId(prod.id());
        rule.setProductCode(prod.productCode());
        rule.setProductName(prod.productName());
        rule.setCustomerId(req.getCustomerId());
        rule.setUnitPrice(req.getUnitPrice());
        rule.setDiscountPercentage(req.getDiscountPercentage() != null ? req.getDiscountPercentage() : BigDecimal.ZERO);
        rule.setEffectiveFrom(req.getEffectiveFrom());
        rule.setEffectiveTo(req.getEffectiveTo());
        PriceRule saved = ruleRepo.save(rule);

        writeHistory(saved, oldPrice, oldDiscount, req.getChangedBy(), "Rule updated");
        return PricingMapper.toRule(saved);
    }

    @Transactional
    public PriceRuleResponse changeStatus(Long id, ChangeStatusRequest req) {
        PriceRule rule = ruleRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Price rule not found: " + id));
        rule.setIsActive(req.getIsActive());
        return PricingMapper.toRule(ruleRepo.save(rule));
    }

    @Transactional(readOnly = true)
    public List<PriceHistoryResponse> history(Long id) {
        if (!ruleRepo.existsById(id))
            throw new ResourceNotFoundException("Price rule not found: " + id);
        return historyRepo.findByPriceRuleIdOrderByChangedAtDesc(id)
                .stream().map(PricingMapper::toHistory).toList();
    }

    @Transactional(readOnly = true)
    public ResolvedPriceResponse resolve(Long productId, Long customerId, LocalDate onDate) {
        LocalDate date = onDate != null ? onDate : LocalDate.now();
        List<PriceRule> candidates = ruleRepo.findActiveForProductOnDate(productId, date);
        if (candidates.isEmpty())
            throw new ResourceNotFoundException("No price rule matches product " + productId + " on " + date);

        // 1. customer-specific
        PriceRule chosen = null;
        if (customerId != null) {
            chosen = candidates.stream()
                    .filter(r -> customerId.equals(r.getCustomerId()))
                    .min(Comparator.comparing(PriceRule::getId))
                    .orElse(null);
        }

        // 2. default price book
        if (chosen == null) {
            chosen = candidates.stream()
                    .filter(r -> Boolean.TRUE.equals(r.getPriceBook().getIsDefault()))
                    .min(Comparator.comparing(PriceRule::getId))
                    .orElse(null);
        }

        // 3. any
        if (chosen == null) {
            chosen = candidates.stream().min(Comparator.comparing(PriceRule::getId)).orElseThrow();
        }

        BigDecimal net = chosen.getUnitPrice()
                .multiply(BigDecimal.ONE.subtract(chosen.getDiscountPercentage()
                        .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);

        return new ResolvedPriceResponse(
                chosen.getProductId(), chosen.getProductCode(), chosen.getProductName(),
                customerId, date, chosen.getId(), chosen.getRuleCode(), chosen.getPriceBook().getBookCode(),
                chosen.getUnitPrice(), chosen.getDiscountPercentage(), net
        );
    }

    @Transactional(readOnly = true)
    public PricingSummaryCounts summary() {
        String defaultCode = bookRepo.findFirstByIsDefaultTrue()
                .map(PriceBook::getBookCode).orElse(null);
        return new PricingSummaryCounts(
                bookRepo.count(),
                ruleRepo.countByIsActiveTrue(),
                ruleRepo.countByCustomerIdIsNotNullAndIsActiveTrue(),
                defaultCode
        );
    }

    private void checkDuplicate(Long bookId, Long productId, Long customerId, Long excludeRuleId) {
        var page = ruleRepo.search(null, bookId, null, false, null, Pageable.unpaged());
        boolean exists = page.getContent().stream()
                .filter(r -> !r.getId().equals(excludeRuleId))
                .anyMatch(r -> r.getProductId().equals(productId)
                        && eqCustomer(r.getCustomerId(), customerId));
        if (exists)
            throw new ConflictException("A rule already exists for this (book, product, customer)");
    }

    private boolean eqCustomer(Long a, Long b) {
        if (a == null && b == null) return true;
        return a != null && a.equals(b);
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from == null) throw new BusinessRuleException("effectiveFrom is required");
        if (to != null && to.isBefore(from))
            throw new BusinessRuleException("effectiveTo cannot be before effectiveFrom");
    }

    private void writeHistory(PriceRule saved, BigDecimal oldPrice, BigDecimal oldDiscount, Long changedBy, String reason) {
        PriceHistory h = new PriceHistory();
        h.setPriceRuleId(saved.getId());
        h.setOldUnitPrice(oldPrice);
        h.setNewUnitPrice(saved.getUnitPrice());
        h.setOldDiscount(oldDiscount);
        h.setNewDiscount(saved.getDiscountPercentage());
        h.setReason(reason);
        h.setChangedBy(changedBy);
        historyRepo.save(h);
    }
}