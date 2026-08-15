package com.ecommerce.orders.controller;

import com.ecommerce.orders.domain.OrderStatus;
import com.ecommerce.orders.dto.CreateOrderRequest;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.dto.UpdateOrderStatusRequest;
import com.ecommerce.orders.handler.OrderServiceHandler;
import com.ecommerce.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    /** Creation goes through {@link OrderService} so the Kafka event is published; the remaining
     *  read/status operations aren't on that interface yet and still call the handler directly. */
    private final OrderService orderService;
    private final OrderServiceHandler orderServiceHandler;

    public OrderController(OrderService orderService, OrderServiceHandler orderServiceHandler) {
        this.orderService = orderService;
        this.orderServiceHandler = orderServiceHandler;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse order = orderService.createOrder(request);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.id())).body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderServiceHandler.getOrder(id));
    }

    @GetMapping("/by-number/{orderNumber}")
    public ResponseEntity<OrderResponse> getOrderByNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(orderServiceHandler.getOrderByNumber(orderNumber));
    }

    /** Scoped by {@code customerId} because that's what {@code OrderRepository} exposes — there is no admin/find-all query. */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> listOrders(
            @RequestParam UUID customerId,
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(orderServiceHandler.listOrders(customerId, status, pageable));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderServiceHandler.cancelOrder(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderServiceHandler.updateStatus(id, request.status()));
    }
}
