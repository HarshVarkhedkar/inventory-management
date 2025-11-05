package com.inventory.app.integration;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.repository.InventoryStockRepository;
import com.inventory.app.service.InventoryStockService;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Inventory Integration Tests")
class InventoryIntegrationTest {

    @Autowired
    private InventoryStockService inventoryService;

    @Autowired
    private InventoryStockRepository inventoryRepository;

    @BeforeEach
    void setUp() {
        inventoryRepository.deleteAll();
    }

    @Test
    @DisplayName("Integration Test 1: Full CRUD Operations For Inventory")
    void testFullCrudOperations() {
        // Create
        InventoryStock item = new InventoryStock();
        item.setProductName("Integration Test Product");
        item.setPricePerQuantity(1000.0);
        item.setUnit(10);

        InventoryStock saved = inventoryService.addItem(item);
        assertThat(saved.getProductId()).isNotNull();
        assertThat(saved.getTotalPrice()).isEqualTo(10000.0);

        // Read
        InventoryStock retrieved = inventoryService.getItemByProductName("Integration Test Product");
        assertThat(retrieved.getUnit()).isEqualTo(10);

        // Update
        InventoryStock updateInfo = new InventoryStock();
        updateInfo.setUnit(20);
        InventoryStock updated = inventoryService.updateItem(saved.getProductId(), updateInfo);
        assertThat(updated.getUnit()).isEqualTo(20);
        assertThat(updated.getTotalPrice()).isEqualTo(20000.0);

        // Delete
        inventoryService.deleteItem(saved.getProductId());
        List<InventoryStock> allItems = inventoryService.getAllItems();
        assertThat(allItems).isEmpty();
    }

    @Test
    @DisplayName("Integration Test 2: Total Price Calculation Works")
    void testTotalPriceCalculation() {
        InventoryStock item = new InventoryStock();
        item.setProductName("Calculator Test");
        item.setPricePerQuantity(250.0);
        item.setUnit(40);

        InventoryStock saved = inventoryService.addItem(item);
        assertThat(saved.getTotalPrice()).isEqualTo(10000.0);

        // Update and verify recalculation
        InventoryStock update = new InventoryStock();
        update.setPricePerQuantity(300.0);
        update.setUnit(50);
        InventoryStock updated = inventoryService.updateItem(saved.getProductId(), update);
        assertThat(updated.getTotalPrice()).isEqualTo(15000.0);
    }
}