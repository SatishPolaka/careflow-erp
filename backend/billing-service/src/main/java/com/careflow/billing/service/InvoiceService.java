package com.careflow.billing.service;

import com.careflow.billing.client.OrderClient;
import com.careflow.billing.client.dto.OrderClientDto;
import com.careflow.billing.common.PageResponse;
import com.careflow.billing.common.exception.BusinessRuleException;
import com.careflow.billing.common.exception.ConflictException;
import com.careflow.billing.common.exception.ResourceNotFoundException;
import com.careflow.billing.domain.entity.*;
import com.careflow.billing.domain.repository.InvoicePaymentRepository;
import com.careflow.billing.domain.repository.InvoiceRepository;
import com.careflow.billing.dto.request.*;
import com.careflow.billing.dto.response.*;
import com.careflow.billing.mapper.BillingMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final InvoicePaymentRepository paymentRepo;
    private final OrderClient orderClient;

    public InvoiceService(InvoiceRepository invoiceRepo, InvoicePaymentRepository paymentRepo, OrderClient orderClient) {
        this.invoiceRepo = invoiceRepo;
        this.paymentRepo = paymentRepo;
        this.orderClient = orderClient;
    }

    @Transactional
    public InvoiceResponse create(CreateInvoiceRequest req) {
        validateDates(req.getInvoiceDate(), req.getDueDate());
        if (req.getItems() == null || req.getItems().isEmpty())
            throw new BusinessRuleException("Invoice must contain at least one item");

        Invoice inv = new Invoice();
        inv.setInvoiceNumber(invoiceRepo.nextInvoiceNumber());
        inv.setCustomerId(req.getCustomerId());
        inv.setCustomerName(req.getCustomerName());
        inv.setOrderId(req.getOrderId());
        inv.setOrderNumber(req.getOrderNumber());
        inv.setCurrencyCode("INR");
        inv.setInvoiceDate(req.getInvoiceDate());
        inv.setDueDate(req.getDueDate());
        inv.setNotes(req.getNotes());
        inv.setCreatedBy(req.getCreatedBy());
        inv.setStatus("DRAFT");

        for (InvoiceItemRequest ir : req.getItems()) {
            inv.getItems().add(buildItem(inv, ir));
        }
        recalc(inv);

        InvoiceStatusHistory h = new InvoiceStatusHistory();
        h.setInvoice(inv);
        h.setFromStatus(null);
        h.setToStatus("DRAFT");
        h.setRemarks("Invoice created");
        h.setChangedBy(req.getCreatedBy());
        inv.getStatusHistory().add(h);

        return BillingMapper.toDetail(invoiceRepo.save(inv));
    }

    @Transactional
    public InvoiceResponse createFromOrder(Long orderId, CreateInvoiceFromOrderRequest req) {
        OrderClientDto order = orderClient.getOrder(orderId);
        if (!List.of("CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED").contains(order.status()))
            throw new ConflictException("Order must be confirmed before invoicing (status: " + order.status() + ")");

        validateDates(req.getInvoiceDate(), req.getDueDate());

        Invoice inv = new Invoice();
        inv.setInvoiceNumber(invoiceRepo.nextInvoiceNumber());
        inv.setCustomerId(order.customerId());
        inv.setCustomerName(order.customerName());
        inv.setOrderId(order.id());
        inv.setOrderNumber(order.orderNumber());
        inv.setCurrencyCode(order.currencyCode() != null ? order.currencyCode() : "INR");
        inv.setInvoiceDate(req.getInvoiceDate());
        inv.setDueDate(req.getDueDate());
        inv.setNotes(req.getNotes());
        inv.setCreatedBy(req.getCreatedBy());
        inv.setStatus("DRAFT");

        for (OrderClientDto.ItemDto oi : order.items()) {
            InvoiceItem it = new InvoiceItem();
            it.setInvoice(inv);
            it.setProductId(oi.productId());
            it.setProductCode(oi.productCode());
            it.setProductName(oi.productName());
            it.setUomCode(oi.uomCode());
            it.setQuantity(oi.quantity());
            it.setUnitPrice(oi.unitPrice());
            it.setTaxPercentage(oi.taxPercentage() != null ? oi.taxPercentage() : BigDecimal.ZERO);
            it.setDiscountPercentage(oi.discountPercentage() != null ? oi.discountPercentage() : BigDecimal.ZERO);
            computeLine(it);
            inv.getItems().add(it);
        }
        recalc(inv);

        InvoiceStatusHistory h = new InvoiceStatusHistory();
        h.setInvoice(inv);
        h.setFromStatus(null);
        h.setToStatus("DRAFT");
        h.setRemarks("Invoice created from order " + order.orderNumber());
        h.setChangedBy(req.getCreatedBy());
        inv.getStatusHistory().add(h);

        return BillingMapper.toDetail(invoiceRepo.save(inv));
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getById(Long id) {
        Invoice inv = invoiceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
        return BillingMapper.toDetail(inv);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getByNumber(String invoiceNumber) {
        Invoice inv = invoiceRepo.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceNumber));
        return BillingMapper.toDetail(inv);
    }

    @Transactional(readOnly = true)
    public PageResponse<InvoiceSummaryResponse> list(String search, String status, Long customerId,
                                                     LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        Page<Invoice> page = invoiceRepo.search(search, status, customerId, dateFrom, dateTo, pageable);
        return new PageResponse<>(page.map(BillingMapper::toSummary));
    }

    @Transactional
    public InvoiceResponse update(Long id, CreateInvoiceRequest req) {
        Invoice inv = invoiceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
        if (!"DRAFT".equals(inv.getStatus()))
            throw new ConflictException("Cannot modify invoice in status " + inv.getStatus());

        validateDates(req.getInvoiceDate(), req.getDueDate());
        if (req.getItems() == null || req.getItems().isEmpty())
            throw new BusinessRuleException("Invoice must contain at least one item");

        inv.setCustomerId(req.getCustomerId());
        inv.setCustomerName(req.getCustomerName());
        inv.setInvoiceDate(req.getInvoiceDate());
        inv.setDueDate(req.getDueDate());
        inv.setNotes(req.getNotes());

        inv.getItems().clear();
        for (InvoiceItemRequest ir : req.getItems()) {
            inv.getItems().add(buildItem(inv, ir));
        }
        recalc(inv);
        return BillingMapper.toDetail(invoiceRepo.save(inv));
    }

    @Transactional
    public InvoiceResponse changeStatus(Long id, ChangeInvoiceStatusRequest req) {
        Invoice inv = invoiceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));

        String from = inv.getStatus();
        String to = req.getStatus();
        if (to.equals("PARTIALLY_PAID") || to.equals("PAID"))
            throw new BusinessRuleException("Paid statuses are set automatically via payments");
        if (to.equals("CANCELLED") && inv.getAmountPaid().compareTo(BigDecimal.ZERO) > 0)
            throw new BusinessRuleException("Cannot cancel invoice with recorded payments");
        if (!isAllowedTransition(from, to))
            throw new ConflictException("Invalid status transition: " + from + " -> " + to);

        inv.setStatus(to);
        InvoiceStatusHistory h = new InvoiceStatusHistory();
        h.setInvoice(inv);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setRemarks(req.getRemarks());
        h.setChangedBy(req.getChangedBy());
        inv.getStatusHistory().add(h);
        return BillingMapper.toDetail(invoiceRepo.save(inv));
    }

    @Transactional
    public PaymentResponse recordPayment(Long invoiceId, PaymentRequest req) {
        Invoice inv = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));
        if (!List.of("ISSUED", "PARTIALLY_PAID").contains(inv.getStatus()))
            throw new ConflictException("Cannot pay invoice in status " + inv.getStatus());
        if (req.getAmount().compareTo(inv.getBalanceDue()) > 0)
            throw new BusinessRuleException("Payment exceeds balance due (" + inv.getBalanceDue() + ")");

        InvoicePayment pay = new InvoicePayment();
        pay.setPaymentReceiptNumber(paymentRepo.nextPaymentReceiptNumber());
        pay.setInvoice(inv);
        pay.setPaymentDate(req.getPaymentDate());
        pay.setAmount(req.getAmount());
        pay.setMethod(req.getMethod());
        pay.setReferenceNo(req.getReferenceNo());
        pay.setRemarks(req.getRemarks());
        pay.setCreatedBy(req.getCreatedBy());
        InvoicePayment saved = paymentRepo.save(pay);

        inv.setAmountPaid(inv.getAmountPaid().add(req.getAmount()));
        inv.setBalanceDue(inv.getGrandTotal().subtract(inv.getAmountPaid()));
        String newStatus = inv.getBalanceDue().compareTo(BigDecimal.ZERO) == 0 ? "PAID" : "PARTIALLY_PAID";
        String oldStatus = inv.getStatus();
        if (!newStatus.equals(oldStatus)) {
            inv.setStatus(newStatus);
            InvoiceStatusHistory h = new InvoiceStatusHistory();
            h.setInvoice(inv);
            h.setFromStatus(oldStatus);
            h.setToStatus(newStatus);
            h.setRemarks("Payment recorded (" + saved.getPaymentReceiptNumber() + ")");
            h.setChangedBy(req.getCreatedBy());
            inv.getStatusHistory().add(h);
        }
        invoiceRepo.save(inv);
        return BillingMapper.toPayment(saved);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listPayments(Long invoiceId) {
        if (!invoiceRepo.existsById(invoiceId))
            throw new ResourceNotFoundException("Invoice not found: " + invoiceId);
        return paymentRepo.findByInvoiceIdOrderByCreatedAtDesc(invoiceId)
                .stream().map(BillingMapper::toPayment).toList();
    }

    @Transactional(readOnly = true)
    public List<InvoiceStatusHistoryResponse> history(Long invoiceId) {
        Invoice inv = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));
        return inv.getStatusHistory().stream().map(BillingMapper::toHistory).toList();
    }

    @Transactional(readOnly = true)
    public BillingSummaryCounts summary() {
        List<Invoice> all = invoiceRepo.findAll();
        BigDecimal totalAmount = BigDecimal.ZERO, totalPaid = BigDecimal.ZERO, outstanding = BigDecimal.ZERO;
        for (Invoice i : all) {
            totalAmount = totalAmount.add(i.getGrandTotal());
            totalPaid = totalPaid.add(i.getAmountPaid());
            outstanding = outstanding.add(i.getBalanceDue());
        }
        return new BillingSummaryCounts(
                invoiceRepo.count(),
                invoiceRepo.countByStatus("DRAFT"),
                invoiceRepo.countByStatus("ISSUED"),
                invoiceRepo.countByStatus("PARTIALLY_PAID"),
                invoiceRepo.countByStatus("PAID"),
                invoiceRepo.countByStatus("CANCELLED"),
                totalAmount, totalPaid, outstanding
        );
    }

    private boolean isAllowedTransition(String from, String to) {
        return switch (from) {
            case "DRAFT" -> to.equals("ISSUED") || to.equals("CANCELLED");
            case "ISSUED" -> to.equals("CANCELLED");
            case "PARTIALLY_PAID" -> false;
            case "PAID" -> false;
            case "CANCELLED" -> false;
            default -> false;
        };
    }

    private void validateDates(LocalDate invoiceDate, LocalDate dueDate) {
        if (invoiceDate == null) throw new BusinessRuleException("Invoice date is required");
        if (dueDate != null && dueDate.isBefore(invoiceDate))
            throw new BusinessRuleException("Due date cannot be before invoice date");
    }

    private InvoiceItem buildItem(Invoice inv, InvoiceItemRequest ir) {
        InvoiceItem it = new InvoiceItem();
        it.setInvoice(inv);
        it.setProductId(ir.getProductId());
        it.setProductCode(ir.getProductCode());
        it.setProductName(ir.getProductName());
        it.setUomCode(ir.getUomCode());
        it.setQuantity(ir.getQuantity());
        it.setUnitPrice(ir.getUnitPrice());
        it.setTaxPercentage(ir.getTaxPercentage() != null ? ir.getTaxPercentage() : BigDecimal.ZERO);
        it.setDiscountPercentage(ir.getDiscountPercentage() != null ? ir.getDiscountPercentage() : BigDecimal.ZERO);
        computeLine(it);
        return it;
    }

    private void computeLine(InvoiceItem it) {
        BigDecimal qty = BigDecimal.valueOf(it.getQuantity());
        BigDecimal sub = qty.multiply(it.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal disc = sub.multiply(it.getDiscountPercentage()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal net = sub.subtract(disc);
        BigDecimal tax = net.multiply(it.getTaxPercentage()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        it.setLineSubtotal(sub);
        it.setLineDiscount(disc);
        it.setLineTax(tax);
        it.setLineTotal(net.add(tax));
    }

    private void recalc(Invoice inv) {
        BigDecimal sub = BigDecimal.ZERO, disc = BigDecimal.ZERO, tax = BigDecimal.ZERO, total = BigDecimal.ZERO;
        for (InvoiceItem it : inv.getItems()) {
            sub = sub.add(it.getLineSubtotal());
            disc = disc.add(it.getLineDiscount());
            tax = tax.add(it.getLineTax());
            total = total.add(it.getLineTotal());
        }
        inv.setSubtotal(sub.setScale(2, RoundingMode.HALF_UP));
        inv.setDiscountTotal(disc.setScale(2, RoundingMode.HALF_UP));
        inv.setTaxTotal(tax.setScale(2, RoundingMode.HALF_UP));
        inv.setGrandTotal(total.setScale(2, RoundingMode.HALF_UP));
        inv.setBalanceDue(total.setScale(2, RoundingMode.HALF_UP).subtract(inv.getAmountPaid()));
    }
}