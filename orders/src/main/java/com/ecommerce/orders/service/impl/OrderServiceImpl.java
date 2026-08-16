package com.ecommerce.orders.service.impl;

import com.ecommerce.orders.dto.CreateOrderRequest;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.dto.messages.OrderCreateEvent;
import com.ecommerce.orders.handler.OrderServiceHandler;
import com.ecommerce.orders.messaging.OrderMessageCreatePublisher;
import com.ecommerce.orders.service.OrderService;
import io.swagger.v3.oas.annotations.servers.Server;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderServiceHandler orderServiceHandler;
    private final OrderMessageCreatePublisher orderMessageCreatePublisher;

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        OrderResponse order = orderServiceHandler.createOrder(request);
        order.items().stream()
                .map(item -> OrderCreateEvent.from(item, order.orderNumber()))
                .forEach(orderMessageCreatePublisher::publish);
        return order;
    }
}
