package com.ecommerce.inventory.messaging.consumer.impl;

import com.ecommerce.inventory.domain.StockRelease;
import com.ecommerce.inventory.dto.messages.InventoryReleasedEvent;
import com.ecommerce.inventory.dto.messages.InventoryReleaseCommand;
import com.ecommerce.inventory.messaging.consumer.InventoryReleaseMessageListener;
import com.ecommerce.inventory.messaging.producer.InventoryReplyPublisher;
import com.ecommerce.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class InventoryReleaseMessageListenerImpl implements InventoryReleaseMessageListener {

    private final InventoryService inventoryService;
    private final InventoryReplyPublisher inventoryReplyPublisher;

    @Override
    public void releaseStock(InventoryReleaseCommand inventoryReleaseCommand) {
        List<StockRelease> releases = inventoryReleaseCommand.lines().stream()
                .map(line -> new StockRelease(line.offerId(), line.quantity()))
                .toList();

        int released = inventoryService.releaseStock(releases);

        log.info("Released {} line(s) for order {}: {}",
                released, inventoryReleaseCommand.orderNumber(), inventoryReleaseCommand.reason());

        inventoryReplyPublisher.publishReleased(InventoryReleasedEvent.from(inventoryReleaseCommand));
    }
}
