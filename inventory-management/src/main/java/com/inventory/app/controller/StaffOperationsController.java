package com.inventory.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.dto.OrderRequest;
import com.inventory.app.dto.OrderResponse;
import com.inventory.app.model.InventoryStock;
import com.inventory.app.model.Order;
import com.inventory.app.service.InventoryStockService;
import com.inventory.app.service.OrderService;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class StaffOperationsController {

    @Autowired
    private InventoryStockService inventoryService;

    @Autowired
    private OrderService orderService;

    // ===== VIEW INVENTORY (READ-ONLY FOR STAFF) =====
    
    @GetMapping("/inventory/view")
    public ResponseEntity<List<InventoryStock>> viewInventory() {
        return ResponseEntity.ok(inventoryService.getAllItems());
    }

    @GetMapping("/inventory/search/{name}")
    public ResponseEntity<InventoryStock> searchProduct(@PathVariable String name) {
        return ResponseEntity.ok(inventoryService.getItemByProductName(name));
    }

    // ===== ORDER PLACEMENT (STAFF CAN PLACE ORDERS) =====
    
    @PostMapping("/orders/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest) {
        OrderResponse response = orderService.placeOrder(orderRequest);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/orders/view")
    public ResponseEntity<List<Order>> viewOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/orders/customer/{email}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable String email) {
        return ResponseEntity.ok(orderService.getOrdersByCustomerEmail(email));
    }
}