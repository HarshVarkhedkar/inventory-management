package com.inventory.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.service.CsvExportService;
import com.inventory.app.service.InventoryStockService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryStockController {

    @Autowired
    private InventoryStockService service;

    @Autowired
    private CsvExportService csvExportService;

    @GetMapping("/getAllItem")
    public List<InventoryStock> getAllItems() {
        return service.getAllItems();
    }

    @GetMapping("/getItemDetailsWithProductCode/{name}")
    public InventoryStock getItemByName(@PathVariable String name) {
        return service.getItemByProductName(name);
    }

    @PostMapping("/addItem")
    public InventoryStock addItem(@RequestBody InventoryStock stock) {
        return service.addItem(stock);
    }

    @PutMapping("/updateItem/{id}")
    public InventoryStock updateItem(@PathVariable Long id, @RequestBody InventoryStock stock) {
        return service.updateItem(id, stock);
    }

    @DeleteMapping("/deleteItem/{id}")
    public String deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return "Item deleted successfully!";
    }

 
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportInventoryToCsv() {
        try {
            List<InventoryStock> allItems = service.getAllItems();
            
            if (allItems.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            byte[] csvData = csvExportService.exportInventoryToCsv(allItems);
            String filename = csvExportService.generateCsvFilename();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csvData);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}