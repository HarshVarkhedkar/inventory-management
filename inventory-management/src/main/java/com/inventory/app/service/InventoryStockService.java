package com.inventory.app.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.repository.InventoryStockRepository;

@Service
public class InventoryStockService {

    @Autowired
    private InventoryStockRepository repo;

    @Autowired
    private EmailService emailService;

    @Value("${inventory.low.stock.threshold:2}")
    private int lowStockThreshold;

    public List<InventoryStock> getAllItems() {
        return repo.findAll();
    }

    public InventoryStock getItemByProductName(String productName) {
        InventoryStock item = repo.findByProductName(productName);
        if (item == null) {
            throw new RuntimeException("Product not found with name: " + productName);
        }
        return item;
    }

    @Transactional
    public InventoryStock addItem(InventoryStock stock) {
        if (stock.getProductName() == null || stock.getProductName().trim().isEmpty()) {
            throw new RuntimeException("Product name is required");
        }
        
        if (stock.getPricePerQuantity() == null || stock.getPricePerQuantity() <= 0) {
            throw new RuntimeException("Price per quantity must be greater than 0");
        }
        
        if (stock.getUnit() == null || stock.getUnit() <= 0) {
            throw new RuntimeException("Unit must be greater than 0");
        }
        
        if (stock.getModelname() != null && stock.getModelname().trim().isEmpty()) {
            throw new RuntimeException("Model name cannot be empty if provided");
        }
        
        InventoryStock savedStock = repo.save(stock);
        
        checkAndSendLowStockAlert(savedStock);
        
        return savedStock;
    }

    @Transactional
    public InventoryStock updateItem(Long id, InventoryStock newItem) {
        Optional<InventoryStock> optionalStock = repo.findById(id);
        
        if (optionalStock.isEmpty()) {
            throw new RuntimeException("Item not found with id: " + id);
        }
        
        InventoryStock existing = optionalStock.get();
        
        Integer oldUnit = existing.getUnit();
        
        if (newItem.getProductName() != null && !newItem.getProductName().trim().isEmpty()) {
            existing.setProductName(newItem.getProductName());
        }
        if (newItem.getModelname() != null && !newItem.getModelname().trim().isEmpty()) {
            existing.setModelname(newItem.getModelname());
        }
        if (newItem.getPricePerQuantity() != null && newItem.getPricePerQuantity() > 0) {
            existing.setPricePerQuantity(newItem.getPricePerQuantity());
        }
        if (newItem.getUnit() != null && newItem.getUnit() > 0) {
            existing.setUnit(newItem.getUnit());
        }
        if (newItem.getStatus() != null && !newItem.getStatus().trim().isEmpty()) {
            existing.setStatus(newItem.getStatus());
        }
        
        InventoryStock updatedStock = repo.save(existing);
        
        if (newItem.getUnit() != null && !newItem.getUnit().equals(oldUnit)) {
            checkAndSendLowStockAlert(updatedStock);
        }
        
        return updatedStock;
    }

    @Transactional
    public void deleteItem(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Item not found with id: " + id);
        }
        repo.deleteById(id);
    }


    private void checkAndSendLowStockAlert(InventoryStock stock) {
        if (stock.getUnit() != null && stock.getUnit() <= lowStockThreshold) {
            System.out.println("Low stock detected for: " + stock.getProductName() + 
                             " (Quantity: " + stock.getUnit() + ")");
            
            emailService.sendLowStockAlertHtml(stock);
        }
    }

 
    public List<InventoryStock> getLowStockItems() {
        return repo.findAll().stream()
                .filter(item -> item.getUnit() != null && item.getUnit() <= lowStockThreshold)
                .toList();
    }

    public void checkAllLowStockItems() {
        List<InventoryStock> lowStockItems = getLowStockItems();
        System.out.println("Found " + lowStockItems.size() + " items with low stock");
        
        for (InventoryStock item : lowStockItems) {
            emailService.sendLowStockAlertHtml(item);
        }
    }
}