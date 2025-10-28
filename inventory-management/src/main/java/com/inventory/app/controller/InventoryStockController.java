package com.inventory.app.controller;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.service.InventoryStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryStockController {

    @Autowired
    private InventoryStockService service;

    // 1. Get all items
    @GetMapping("/getAllItem")
    public List<InventoryStock> getAllItems() {
        return service.getAllItems();
    }

    // 2. Get item details by product name
    @GetMapping("/getItemDetailsWithProductCode/{name}")
    public InventoryStock getItemByName(@PathVariable String name) {
        return service.getItemByProductName(name);
    }

    // 3. Insert item
    @PostMapping("/addItem")
    public InventoryStock addItem(@RequestBody InventoryStock stock) {
        return service.addItem(stock);
    }

    // 4. Update item
    @PutMapping("/updateItem/{id}")
    public InventoryStock updateItem(@PathVariable Long id, @RequestBody InventoryStock stock) {
        return service.updateItem(id, stock);
    }

    // 5. Delete item
    @DeleteMapping("/deleteItem/{id}")
    public String deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return "Item deleted successfully!";
    }
}
