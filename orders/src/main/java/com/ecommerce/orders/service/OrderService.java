package com.ecommerce.orders.service;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.domain.OrderStatus;
import com.ecommerce.orders.dto.CreateOrderLineItemRequest;
import com.ecommerce.orders.dto.CreateOrderRequest;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderItem;
import com.ecommerce.orders.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Owns creation and mutation of the {@link Order} aggregate. Entities stay plain data holders;
 * every invariant (total calculation, status legality) is enforced here instead.
 */
@Service
public class OrderService {

    private static final int AMOUNT_SCALE = 2;
    private static final DateTimeFormatter ORDER_NUMBER_DATE = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomerId(request.customerId());
        order.setStatus(OrderStatus.PENDING);
        order.setCurrency(request.currency().toUpperCase());
        order.setShippingAddress(request.shippingAddress());
        order.setCorrelationId(UUID.randomUUID());

        BigDecimal totalAmount = BigDecimal.ZERO.setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);
        for (CreateOrderLineItemRequest itemRequest : request.items()) {
            OrderItem item = toOrderItem(itemRequest, order);
            order.getItems().add(item);
            totalAmount = totalAmount.add(item.getTotalPrice());
        }
        order.setTotalAmount(totalAmount);

        Order saved = orderRepository.save(order);
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findWithItemsByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> listOrders(UUID customerId, OrderStatus status, Pageable pageable) {
        Page<Order> orders = status != null
                ? orderRepository.findByCustomerIdAndStatus(customerId, status, pageable)
                : orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
        return orders.map(OrderResponse::from);
    }

    /** Customer-initiated cancellation. Legality of the move is decided by {@link OrderStatus#canTransitionTo}. */
    @Transactional
    public OrderResponse cancelOrder(UUID id) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        transitionTo(order, OrderStatus.CANCELLATION_PENDING);
        return OrderResponse.from(orderRepository.save(order));
    }

    /**
     * Generic status transition, mainly for saga step handlers (e.g. an inventory/payment/shipping
     * reply consumer) to drive the order through the workflow once those consumers exist.
     */
    @Transactional
    public OrderResponse updateStatus(UUID id, OrderStatus target) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        transitionTo(order, target);
        return OrderResponse.from(orderRepository.save(order));
    }

    private void transitionTo(Order order, OrderStatus target) {
        if (!order.getStatus().canTransitionTo(target)) {
            throw new IllegalOrderStateTransitionException(order.getStatus(), target);
        }
        order.setStatus(target);
    }

    private OrderItem toOrderItem(CreateOrderLineItemRequest request, Order order) {
        BigDecimal unitPrice = request.unitPrice().setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.quantity()))
                .setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(request.productId());
        item.setProductName(request.productName());
        item.setQuantity(request.quantity());
        item.setUnitPrice(unitPrice);
        item.setTotalPrice(totalPrice);
        return item;
    }

    /**
     * Human-readable, still-unique order number: a date prefix for sortability/debugging plus a
     * UUID-derived suffix so we don't need a round trip to the database to avoid collisions.
     */
    private String generateOrderNumber() {
        String datePart = ORDER_NUMBER_DATE.format(Instant.now());
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + datePart + "-" + suffix;
    }
}
