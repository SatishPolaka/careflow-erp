package com.careflow.order.service;

import com.careflow.order.client.CustomerClient;
import com.careflow.order.client.ProductClient;
import com.careflow.order.client.dto.CustomerClientDto;
import com.careflow.order.client.dto.ProductClientDto;
import com.careflow.order.common.PageResponse;
import com.careflow.order.common.exception.BusinessRuleException;
import com.careflow.order.common.exception.ConflictException;
import com.careflow.order.common.exception.ResourceNotFoundException;
import com.careflow.order.domain.entity.*;
import com.careflow.order.domain.repository.OrderRepository;
import com.careflow.order.dto.request.*;
import com.careflow.order.dto.response.*;
import com.careflow.order.mapper.OrderMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "DRAFT", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED");

    private final OrderRepository orderRepo;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepo, CustomerClient customerClient, ProductClient productClient) {
        this.orderRepo = orderRepo;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest req) {
        validateDates(req.getOrderDate(), req.getExpectedDeliveryDate());
        if (req.getItems() == null || req.getItems().isEmpty())
            throw new BusinessRuleException("Order must contain at least one item");

        CustomerClientDto customer = customerClient.getCustomer(req.getCustomerId());
        if (!"ACTIVE".equalsIgnoreCase(customer.accountStatus()))
            throw new BusinessRuleException("Customer is not active: " + req.getCustomerId());
        if (customer.currency() == null)
            throw new BusinessRuleException("Customer has no currency configured");

        Order order = new Order();
        order.setOrderNumber(orderRepo.nextOrderNumber());
        order.setCustomerId(customer.id());
        order.setCustomerName(customer.customerName());
        order.setCurrencyId(customer.currency().id());
        order.setCurrencyCode(customer.currency().currencyCode());
        order.setOrderDate(req.getOrderDate());
        order.setExpectedDeliveryDate(req.getExpectedDeliveryDate());
        order.setNotes(req.getNotes());
        order.setCreatedBy(req.getCreatedBy());
        order.setStatus("DRAFT");

        for (OrderItemRequest ir : req.getItems()) {
            ProductClientDto p = productClient.getProduct(ir.getProductId());
            if (!"ACTIVE".equalsIgnoreCase(p.productStatus()))
                throw new BusinessRuleException("Product is not active: " + ir.getProductId());

            OrderItem item = buildItem(order, ir, p);
            order.getItems().add(item);
        }

        recalculate(order);

        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrder(order);
        h.setFromStatus(null);
        h.setToStatus("DRAFT");
        h.setRemarks("Order created");
        h.setChangedBy(req.getCreatedBy());
        order.getStatusHistory().add(h);

        return OrderMapper.toDetail(orderRepo.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        return OrderMapper.toDetail(o);
    }

    @Transactional(readOnly = true)
    public OrderResponse getByNumber(String orderNumber) {
        Order o = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        return OrderMapper.toDetail(o);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> list(String search, String status, Long customerId,
                                                   LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        Page<Order> page = orderRepo.search(search, status, customerId, dateFrom, dateTo, pageable);
        return new PageResponse<>(page.map(OrderMapper::toSummary));
    }

    @Transactional
    public OrderResponse update(Long id, CreateOrderRequest req) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        if (!"DRAFT".equals(order.getStatus()))
            throw new ConflictException("Cannot modify order in status " + order.getStatus());

        validateDates(req.getOrderDate(), req.getExpectedDeliveryDate());
        if (req.getItems() == null || req.getItems().isEmpty())
            throw new BusinessRuleException("Order must contain at least one item");

        CustomerClientDto customer = customerClient.getCustomer(req.getCustomerId());
        if (!"ACTIVE".equalsIgnoreCase(customer.accountStatus()))
            throw new BusinessRuleException("Customer is not active: " + req.getCustomerId());
        if (customer.currency() == null)
            throw new BusinessRuleException("Customer has no currency configured");

        order.setCustomerId(customer.id());
        order.setCustomerName(customer.customerName());
        order.setCurrencyId(customer.currency().id());
        order.setCurrencyCode(customer.currency().currencyCode());
        order.setOrderDate(req.getOrderDate());
        order.setExpectedDeliveryDate(req.getExpectedDeliveryDate());
        order.setNotes(req.getNotes());

        order.getItems().clear();
        for (OrderItemRequest ir : req.getItems()) {
            ProductClientDto p = productClient.getProduct(ir.getProductId());
            if (!"ACTIVE".equalsIgnoreCase(p.productStatus()))
                throw new BusinessRuleException("Product is not active: " + ir.getProductId());
            order.getItems().add(buildItem(order, ir, p));
        }
        recalculate(order);

        return OrderMapper.toDetail(orderRepo.save(order));
    }

    @Transactional
    public OrderResponse changeStatus(Long id, ChangeOrderStatusRequest req) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));

        String from = order.getStatus();
        String to = req.getStatus();
        if (!VALID_STATUSES.contains(to))
            throw new BusinessRuleException("Invalid status: " + to);
        if (!isAllowedTransition(from, to))
            throw new ConflictException("Invalid status transition: " + from + " -> " + to);

        order.setStatus(to);
        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrder(order);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setRemarks(req.getRemarks());
        h.setChangedBy(req.getChangedBy());
        order.getStatusHistory().add(h);

        return OrderMapper.toDetail(orderRepo.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderStatusHistoryResponse> history(Long id) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        return o.getStatusHistory().stream().map(OrderMapper::toHistory).toList();
    }

    @Transactional(readOnly = true)
    public OrderSummaryCounts summary() {
        long total = orderRepo.count();
        return new OrderSummaryCounts(
                total,
                orderRepo.countByStatus("DRAFT"),
                orderRepo.countByStatus("CONFIRMED"),
                orderRepo.countByStatus("PROCESSING"),
                orderRepo.countByStatus("SHIPPED"),
                orderRepo.countByStatus("DELIVERED"),
                orderRepo.countByStatus("CANCELLED")
        );
    }

    private boolean isAllowedTransition(String from, String to) {
        return switch (from) {
            case "DRAFT" -> to.equals("CONFIRMED") || to.equals("CANCELLED");
            case "CONFIRMED" -> to.equals("PROCESSING") || to.equals("CANCELLED");
            case "PROCESSING" -> to.equals("SHIPPED") || to.equals("CANCELLED");
            case "SHIPPED" -> to.equals("DELIVERED");
            case "DELIVERED", "CANCELLED" -> false;
            default -> false;
        };
    }

    private void validateDates(LocalDate orderDate, LocalDate delivery) {
        if (orderDate == null) throw new BusinessRuleException("Order date is required");
        if (delivery != null && delivery.isBefore(orderDate))
            throw new BusinessRuleException("Expected delivery date cannot be before order date");
    }

    private OrderItem buildItem(Order order, OrderItemRequest ir, ProductClientDto p) {
        BigDecimal qty = BigDecimal.valueOf(ir.getQuantity());
        BigDecimal unitPrice = p.listPrice() != null ? p.listPrice() : BigDecimal.ZERO;
        BigDecimal taxPct = p.taxPercentage() != null ? p.taxPercentage() : BigDecimal.ZERO;
        BigDecimal discPct = ir.getDiscountPercentage() != null ? ir.getDiscountPercentage() : BigDecimal.ZERO;

        BigDecimal lineSubtotal = qty.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineDiscount = lineSubtotal.multiply(discPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal net = lineSubtotal.subtract(lineDiscount);
        BigDecimal lineTax = net.multiply(taxPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal lineTotal = net.add(lineTax);

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(p.id());
        item.setProductCode(p.productCode());
        item.setProductName(p.productName());
        item.setUomCode(p.uom() != null ? p.uom().uomCode() : null);
        item.setQuantity(ir.getQuantity());
        item.setUnitPrice(unitPrice);
        item.setTaxPercentage(taxPct);
        item.setDiscountPercentage(discPct);
        item.setLineSubtotal(lineSubtotal);
        item.setLineDiscount(lineDiscount);
        item.setLineTax(lineTax);
        item.setLineTotal(lineTotal);
        return item;
    }

    private void recalculate(Order order) {
        BigDecimal sub = BigDecimal.ZERO, disc = BigDecimal.ZERO, tax = BigDecimal.ZERO, total = BigDecimal.ZERO;
        for (OrderItem i : order.getItems()) {
            sub = sub.add(i.getLineSubtotal());
            disc = disc.add(i.getLineDiscount());
            tax = tax.add(i.getLineTax());
            total = total.add(i.getLineTotal());
        }
        order.setSubtotal(sub.setScale(2, RoundingMode.HALF_UP));
        order.setDiscountTotal(disc.setScale(2, RoundingMode.HALF_UP));
        order.setTaxTotal(tax.setScale(2, RoundingMode.HALF_UP));
        order.setGrandTotal(total.setScale(2, RoundingMode.HALF_UP));
    }
}