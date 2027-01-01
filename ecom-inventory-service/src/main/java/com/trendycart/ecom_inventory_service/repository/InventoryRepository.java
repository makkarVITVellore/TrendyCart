package com.trendycart.ecom_inventory_service.repository;

import com.trendycart.ecom_inventory_service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    @Query("SELECT 1")
    public Integer dbHealthCheck();
}
