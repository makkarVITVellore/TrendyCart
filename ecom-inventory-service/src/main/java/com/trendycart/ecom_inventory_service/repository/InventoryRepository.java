package com.trendycart.ecom_inventory_service.repository;

import com.trendycart.ecom_inventory_service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
}
