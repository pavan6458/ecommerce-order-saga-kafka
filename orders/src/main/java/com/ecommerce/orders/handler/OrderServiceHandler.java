package com.ecommerce.orders.handler;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.domain.OrderStatus;
import com.ecommerce.orders.dto.CreateOrderLineItemRequest;
import com.ecommerce.orders.dto.CreateOrderRequest;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.domain.CompensationPlan;
import com.ecommerce.orders.dto.messages.InventoryReleaseCommand;
import com.ecommerce.orders.dto.messages.InvoiceGenerateCommand;
import com.ecommerce.orders.dto.messages.PaymentRefundCommand;
import com.ecommerce.orders.dto.messages.ShippingCancelCommand;
import com.ecommerce.orders.dto.messages.ShippingCreateCommand;
import com.ecommerce.orders.dto.messages.VendorAcceptCommand;
import com.ecommerce.orders.dto.messages.VendorReleaseCommand;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderItem;
import com.ecommerce.orders.domain.OrderEventType;
import com.ecommerce.orders.dto.messages.OrderLifecycleEvent;
import com.ecommerce.orders.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderServiceHandler {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceHandler.class);

    private static final int AMOUNT_SCALE = 2;
    private static final DateTimeFormatter ORDER_NUMBER_DATE = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final OrderRepository orderRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    public OrderServiceHandler(OrderRepository orderRepository,
                               ApplicationEventPublisher applicationEventPublisher) {
        this.orderRepository = orderRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    private void announce(Order order, String eventType, String detail) {
        applicationEventPublisher.publishEvent(OrderLifecycleEvent.of(order, eventType, detail));
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomerId(request.customerId());
        order.setPaymentId(request.paymentId());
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

        transitionTo(order, OrderStatus.INVENTORY_RESERVATION_PENDING);

        Order saved = orderRepository.save(order);
        announce(saved, OrderEventType.ORDER_CREATED, null);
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

    @Transactional
    public OrderResponse cancelOrder(UUID id) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        transitionTo(order, OrderStatus.CANCELLATION_PENDING);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateStatus(UUID id, OrderStatus target) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        transitionTo(order, target);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public void markItemReserved(String orderNumber, String productId, UUID offerId) {
        Order order = orderRepository.findWithItemsByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        List<OrderItem> linesForProduct = order.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .toList();

        if (linesForProduct.isEmpty()) {
            log.error("Reservation confirmation for order {} names product {}, which is not on that order",
                    orderNumber, productId);
            return;
        }

        Optional<OrderItem> unreservedLine = linesForProduct.stream()
                .filter(item -> !item.isReserved())
                .findFirst();

        if (unreservedLine.isEmpty()) {
            log.info("Every line for product {} on order {} is already reserved; ignoring duplicate confirmation",
                    productId, orderNumber);
            return;
        }

        OrderItem line = unreservedLine.get();
        line.setReserved(true);
        line.setOfferId(offerId);

        if (!order.getItems().stream().allMatch(OrderItem::isReserved)) {
            log.info("Order {} line for product {} reserved from offer {}; awaiting the remaining lines",
                    orderNumber, productId, offerId);
        } else if (order.getStatus().canTransitionTo(OrderStatus.INVENTORY_RESERVED)) {
            transitionTo(order, OrderStatus.INVENTORY_RESERVED);
            log.info("Order {} fully reserved, moved to INVENTORY_RESERVED", orderNumber);
        } else {
            log.warn("Order {} is fully reserved but sits in {}, which has no path to "
                            + "INVENTORY_RESERVED; stock is held for an order that will not proceed",
                    orderNumber, order.getStatus());
        }

        orderRepository.save(order);
    }

    @Transactional
    public Optional<VendorAcceptCommand> startVendorAcceptance(String orderNumber) {
        Order order = orderRepository.findWithItemsByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() != OrderStatus.INVENTORY_RESERVED) {
            return Optional.empty();
        }

        transitionTo(order, OrderStatus.VENDOR_ACCEPTANCE_PENDING);
        orderRepository.save(order);
        log.info("Order {} sent for vendor acceptance", orderNumber);

        return Optional.of(VendorAcceptCommand.from(order));
    }

    @Transactional
    public void markVendorAccepted(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() == OrderStatus.VENDOR_ACCEPTED) {
            log.info("Order {} is already VENDOR_ACCEPTED; ignoring duplicate reply", orderNumber);
            return;
        }

        transitionTo(order, OrderStatus.VENDOR_ACCEPTED);
        orderRepository.save(order);
        log.info("Order {} accepted by all sellers, moved to VENDOR_ACCEPTED", orderNumber);
    }

    @Transactional
    public Optional<ShippingCreateCommand> startShipping(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() != OrderStatus.VENDOR_ACCEPTED) {
            return Optional.empty();
        }

        transitionTo(order, OrderStatus.SHIPPING_PENDING);
        orderRepository.save(order);
        log.info("Order {} sent for shipping", orderNumber);

        return Optional.of(ShippingCreateCommand.from(order));
    }

    @Transactional
    public void markShipped(String orderNumber, String trackingId) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() == OrderStatus.SHIPPED) {
            log.info("Order {} is already SHIPPED; ignoring duplicate reply", orderNumber);
            return;
        }

        transitionTo(order, OrderStatus.SHIPPED);
        orderRepository.save(order);
        announce(order, OrderEventType.ORDER_SHIPPED, trackingId);
        log.info("Order {} shipped", orderNumber);
    }

    @Transactional
    public Optional<InvoiceGenerateCommand> startInvoicing(String orderNumber) {
        Order order = orderRepository.findWithItemsByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() != OrderStatus.SHIPPED) {
            return Optional.empty();
        }

        transitionTo(order, OrderStatus.INVOICE_PENDING);
        orderRepository.save(order);
        log.info("Order {} sent for invoicing", orderNumber);

        return Optional.of(InvoiceGenerateCommand.from(order));
    }

    @Transactional
    public void markConfirmed(String orderNumber, String invoiceNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() == OrderStatus.CONFIRMED) {
            log.info("Order {} is already CONFIRMED; ignoring duplicate reply", orderNumber);
            return;
        }

        transitionTo(order, OrderStatus.CONFIRMED);
        orderRepository.save(order);
        announce(order, OrderEventType.ORDER_CONFIRMED, invoiceNumber);
        log.info("Order {} invoiced and CONFIRMED", orderNumber);
    }

    @Transactional
    public CompensationPlan beginCompensation(String orderNumber, String reason) {
        Order order = orderRepository.findWithItemsByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (order.getStatus() == OrderStatus.COMPENSATING || order.getStatus().isTerminal()) {
            log.info("Order {} is already {}; ignoring duplicate compensation trigger",
                    orderNumber, order.getStatus());
            return CompensationPlan.nothing();
        }

        boolean consignmentWasBooked = shippingStepCompleted(order.getStatus());
        boolean sellersHadAccepted = vendorStepCompleted(order.getStatus());

        boolean moneyWasTaken = order.getPaymentId() != null;

        transitionTo(order, OrderStatus.COMPENSATING);
        log.info("Order {} entering compensation: {}", orderNumber, reason);

        Optional<ShippingCancelCommand> shipmentCancel = consignmentWasBooked
                ? Optional.of(ShippingCancelCommand.from(order, reason))
                : Optional.empty();

        Optional<PaymentRefundCommand> paymentRefund = moneyWasTaken
                ? Optional.of(PaymentRefundCommand.from(order, reason))
                : Optional.empty();

        Optional<VendorReleaseCommand> vendorRelease = sellersHadAccepted
                ? Optional.of(VendorReleaseCommand.from(order, reason))
                : Optional.empty();

        InventoryReleaseCommand inventoryReleaseCommand = InventoryReleaseCommand.from(order, reason);
        Optional<InventoryReleaseCommand> inventoryRelease = inventoryReleaseCommand.lines().isEmpty()
                ? Optional.empty()
                : Optional.of(inventoryReleaseCommand);

        order.setAwaitingShipmentCancel(shipmentCancel.isPresent());
        order.setAwaitingPaymentRefund(paymentRefund.isPresent());
        order.setAwaitingInventoryRelease(inventoryRelease.isPresent());
        orderRepository.save(order);

        if (shipmentCancel.isEmpty() && paymentRefund.isEmpty() && inventoryRelease.isEmpty()) {

            transitionTo(order, OrderStatus.CANCELLED);
            orderRepository.save(order);
            announce(order, OrderEventType.ORDER_CANCELLED, reason);
            log.info("Order {} had nothing to undo, cancelled immediately", orderNumber);
        }

        return new CompensationPlan(shipmentCancel, paymentRefund, vendorRelease, inventoryRelease);
    }

    private static boolean vendorStepCompleted(OrderStatus status) {
        return switch (status) {
            case VENDOR_ACCEPTED, SHIPPING_PENDING, SHIPPED, INVOICE_PENDING, CONFIRMED -> true;
            default -> false;
        };
    }

    private static boolean shippingStepCompleted(OrderStatus status) {
        return switch (status) {
            case SHIPPED, INVOICE_PENDING, CONFIRMED -> true;
            default -> false;
        };
    }

    @Transactional
    public void confirmInventoryRelease(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (!order.isAwaitingInventoryRelease()) {
            log.info("Order {} was not awaiting an inventory release; ignoring duplicate confirmation",
                    orderNumber);
        } else {
            order.setAwaitingInventoryRelease(false);
        }

        finishCompensationIfComplete(order);
    }

    @Transactional
    public void confirmShipmentCancel(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (!order.isAwaitingShipmentCancel()) {
            log.info("Order {} was not awaiting a shipment cancellation; ignoring duplicate confirmation",
                    orderNumber);
        } else {
            order.setAwaitingShipmentCancel(false);
        }

        finishCompensationIfComplete(order);
    }

    @Transactional
    public void confirmPaymentRefund(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));

        if (!order.isAwaitingPaymentRefund()) {
            log.info("Order {} was not awaiting a refund; ignoring duplicate confirmation", orderNumber);
        } else {
            order.setAwaitingPaymentRefund(false);
        }

        finishCompensationIfComplete(order);
    }

    private void finishCompensationIfComplete(Order order) {
        if (order.getStatus() != OrderStatus.COMPENSATING) {
            log.info("Order {} is {}, not compensating; nothing to finish",
                    order.getOrderNumber(), order.getStatus());
            orderRepository.save(order);
            return;
        }

        if (order.isAwaitingShipmentCancel() || order.isAwaitingPaymentRefund()
                || order.isAwaitingInventoryRelease()) {
            log.info("Order {} still awaiting compensation (shipment: {}, refund: {}, stock: {})",
                    order.getOrderNumber(), order.isAwaitingShipmentCancel(),
                    order.isAwaitingPaymentRefund(), order.isAwaitingInventoryRelease());
            orderRepository.save(order);
            return;
        }

        transitionTo(order, OrderStatus.CANCELLED);
        orderRepository.save(order);
        announce(order, OrderEventType.ORDER_CANCELLED, "All completed steps were reversed");
        log.info("Order {} compensation complete, moved to CANCELLED", order.getOrderNumber());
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

    private String generateOrderNumber() {
        String datePart = ORDER_NUMBER_DATE.format(Instant.now());
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + datePart + "-" + suffix;
    }
}
