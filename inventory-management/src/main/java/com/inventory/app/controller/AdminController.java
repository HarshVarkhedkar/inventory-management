package com.inventory.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.model.Order;
import com.inventory.app.model.Staff;
import com.inventory.app.service.EmailService;
import com.inventory.app.service.InventoryStockService;
import com.inventory.app.service.OrderService;
import com.inventory.app.service.StaffService;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private InventoryStockService inventoryService;

    @Autowired
private EmailService emailService;

    @Autowired
    private StaffService staffService;

    @Autowired
    private OrderService orderService;

    // ===== INVENTORY MANAGEMENT (ADMIN ONLY) =====
    
    @GetMapping("/inventory/all")
    public ResponseEntity<List<InventoryStock>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllItems());
    }

    @PostMapping("/inventory/add")
    public ResponseEntity<InventoryStock> addInventoryItem(@RequestBody InventoryStock stock) {
        return ResponseEntity.ok(inventoryService.addItem(stock));
    }

  

    @PutMapping("/inventory/update/{id}")
    public ResponseEntity<InventoryStock> updateInventoryItem(
            @PathVariable Long id, @RequestBody InventoryStock stock) {
        return ResponseEntity.ok(inventoryService.updateItem(id, stock));
    }

    @DeleteMapping("/inventory/delete/{id}")
    public ResponseEntity<String> deleteInventoryItem(@PathVariable Long id) {
        inventoryService.deleteItem(id);
        return ResponseEntity.ok("Inventory item deleted successfully!");
    }

    // ===== STAFF MANAGEMENT (ADMIN ONLY) =====
    
    @GetMapping("/staff/all")
    public ResponseEntity<List<Staff>> getAllStaff() {
        return ResponseEntity.ok(staffService.getAllStaff());
    }

    @GetMapping("/staff/{id}")
    public ResponseEntity<Staff> getStaffById(@PathVariable Long id) {
        return ResponseEntity.ok(staffService.getStaffById(id));
    }

    @PutMapping("/staff/update/{id}")
    public ResponseEntity<Staff> updateStaff(@PathVariable Long id, @RequestBody Staff staff) {
        return ResponseEntity.ok(staffService.updateStaff(id, staff));
    }

    @DeleteMapping("/staff/delete/{id}")
    public ResponseEntity<String> deleteStaff(@PathVariable Long id) {
        staffService.deleteStaff(id);
        return ResponseEntity.ok("Staff member deleted successfully!");
    }

    // ===== ORDER MANAGEMENT (ADMIN CAN VIEW ALL) =====
    
    @GetMapping("/orders/all")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/orders/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    // ===== LOW STOCK ALERTS =====
    
    @GetMapping("/inventory/low-stock")
    public ResponseEntity<List<InventoryStock>> getLowStockItems() {
        return ResponseEntity.ok(inventoryService.getLowStockItems());
    }
}
