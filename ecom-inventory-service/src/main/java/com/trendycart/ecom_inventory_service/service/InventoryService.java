package com.trendycart.ecom_inventory_service.service;

import com.trendycart.ecom_inventory_service.entity.Inventory;

public interface InventoryService {
    public Inventory checkStock(Long productId);
    public String addProduct(Inventory inventory);

    public String updateProduct( Inventory inventory);

}
