package com.ecommerce.inventory.messaging.consumer.impl;

import com.ecommerce.inventory.dto.messages.OrderCreateEvent;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.messaging.consumer.OrderMessageListener;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
@Slf4j
public class OrderMessageListenerImpl implements OrderMessageListener {
    private final InventoryService inventoryService;
    private final InventoryRepository inventoryRepository;

    @Override
    public void updateInventory(OrderCreateEvent orderCreateEvent) {
        List<Inventory> product = inventoryRepository.findByProductId(orderCreateEvent.productId());
        Optional<Inventory> first = product.stream().filter(item -> item.getQuantity() > 0).findFirst();

        if (first.isPresent() && first.get().getQuantity() >= orderCreateEvent.quantity()) {
            inventoryService.decreaseStock(first.get().getOfferId(), orderCreateEvent.quantity());
        } else {
            log.info("inventory is out");
        }

    }
}
