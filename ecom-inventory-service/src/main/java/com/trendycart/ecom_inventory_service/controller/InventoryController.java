package com.trendycart.ecom_inventory_service.controller;

import com.trendycart.ecom_inventory_service.entity.Inventory;
import com.trendycart.ecom_inventory_service.service.InventoryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService){
        this.inventoryService = inventoryService;
    }

    @GetMapping("/stock/{productId}")
    public Inventory checkInventory(@PathVariable Long productId) throws Exception {
                throw new Exception("Inventory service is down!");
//            return inventoryService.checkStock(productId);
    }

    @PostMapping("/add")
    public String addProduct(@RequestBody Inventory inventory){
        return inventoryService.addProduct(inventory);
    }

    @PutMapping("/update")
    public String updateProduct(
            @RequestBody Inventory inventory){
        return inventoryService.updateProduct(inventory);
    }
}
