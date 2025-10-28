package com.inventory.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.inventory.app.model.InventoryStock;

public interface InventoryStockRepository extends JpaRepository<InventoryStock, Long> {
    InventoryStock findByProductName(String productName);
}
