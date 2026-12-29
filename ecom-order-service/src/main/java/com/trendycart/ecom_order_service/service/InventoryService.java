package com.trendycart.ecom_order_service.service;

import com.trendycart.ecom_order_service.client.InventoryClient;
import com.trendycart.ecom_order_service.dto.InventoryDto;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final InventoryClient inventoryClient;

    public InventoryService(InventoryClient inventoryClient) {
        this.inventoryClient = inventoryClient;
    }

    @Retryable(
            retryFor = RuntimeException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )
    public InventoryDto getInventory(Long productId){
        System.out.println("Calling inventory service for productId: " + productId);
        return inventoryClient.getInventory(productId);
    }
}
