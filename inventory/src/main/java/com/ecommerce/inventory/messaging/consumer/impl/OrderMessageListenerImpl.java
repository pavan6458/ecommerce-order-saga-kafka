package com.ecommerce.inventory.messaging.consumer.impl;

import com.ecommerce.inventory.domain.InsufficientStockException;
import com.ecommerce.inventory.dto.messages.InventoryOutOfStockEvent;
import com.ecommerce.inventory.dto.messages.InventoryReservedEvent;
import com.ecommerce.inventory.dto.messages.OrderCreateEvent;
import com.ecommerce.inventory.messaging.consumer.OrderMessageListener;
import com.ecommerce.inventory.messaging.producer.InventoryReplyPublisher;
import com.ecommerce.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class OrderMessageListenerImpl implements OrderMessageListener {

    private final InventoryService inventoryService;
    private final InventoryReplyPublisher inventoryReplyPublisher;

    @Override
    public void updateInventory(OrderCreateEvent orderCreateEvent) {
        try {
            UUID offerId = inventoryService.reserveStockForProduct(
                    orderCreateEvent.productId(), orderCreateEvent.quantity());

            log.info("Reserved {} x product {} for order {} from offer {}",
                    orderCreateEvent.quantity(), orderCreateEvent.productId(),
                    orderCreateEvent.orderId(), offerId);

            inventoryReplyPublisher.publishReserved(
                    InventoryReservedEvent.from(orderCreateEvent, offerId));

        } catch (InsufficientStockException ex) {
            log.warn("Out of stock for order {}: {}", orderCreateEvent.orderId(), ex.getMessage());

            inventoryReplyPublisher.publishOutOfStock(
                    InventoryOutOfStockEvent.from(orderCreateEvent, ex.getMessage()));
        }
    }
}
