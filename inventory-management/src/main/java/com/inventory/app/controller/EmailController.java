package com.inventory.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.service.EmailService;
import com.inventory.app.service.InventoryStockService;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private InventoryStockService inventoryService;

    /**
     * Test email configuration
     * GET: http://localhost:8080/api/email/test
     */
    @GetMapping("/test")
    public ResponseEntity<String> testEmail() {
        boolean success = emailService.testEmailConfiguration();
        if (success) {
            return ResponseEntity.ok("✅ Test email sent successfully! Check your inbox.");
        } else {
            return ResponseEntity.status(500).body("❌ Failed to send test email. Check configuration.");
        }
    }

    /**
     * Get all low stock items
     * GET: http://localhost:8080/api/email/low-stock-items
     */
    @GetMapping("/low-stock-items")
    public ResponseEntity<List<InventoryStock>> getLowStockItems() {
        List<InventoryStock> lowStockItems = inventoryService.getLowStockItems();
        return ResponseEntity.ok(lowStockItems);
    }

    /**
     * Manually trigger low stock check and send emails for all low stock items
     * GET: http://localhost:8080/api/email/check-low-stock
     */
    @GetMapping("/check-low-stock")
    public ResponseEntity<String> checkLowStock() {
        List<InventoryStock> lowStockItems = inventoryService.getLowStockItems();
        
        if (lowStockItems.isEmpty()) {
            return ResponseEntity.ok("✅ No low stock items found. All inventory levels are good!");
        }
        
        inventoryService.checkAllLowStockItems();
        return ResponseEntity.ok("✅ Low stock check completed. Sent " + lowStockItems.size() + 
                                " email alert(s) for low stock items.");
    }
}