package com.inventory.app.service;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.repository.InventoryStockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InventoryStockService {

    @Autowired
    private InventoryStockRepository repo;

    public List<InventoryStock> getAllItems() {
        return repo.findAll();
    }

    public InventoryStock getItemByProductName(String productName) {
        return repo.findByProductName(productName);
    }

    public InventoryStock addItem(InventoryStock stock) {
        return repo.save(stock);
    }

    public InventoryStock updateItem(Long id, InventoryStock newItem) {
        InventoryStock existing = repo.findById(id).orElseThrow();
        existing.setProductName(newItem.getProductName());
        existing.setPricePerQuantity(newItem.getPricePerQuantity());
        existing.setUnit(newItem.getUnit());
        existing.setStatus(newItem.getStatus());
        return repo.save(existing);
    }

    public void deleteItem(Long id) {
        repo.deleteById(id);
    }
}
