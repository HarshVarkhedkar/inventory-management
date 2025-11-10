package com.inventory.app.service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import com.inventory.app.model.InventoryStock;

@Service
public class CsvExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    /**
     * Export inventory items to CSV format
     */
    public byte[] exportInventoryToCsv(List<InventoryStock> inventoryItems) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .withHeader("Product ID", "Product Name", "Model Name", "Price Per Unit", 
                               "Unit Stock", "Total Price", "Status", "Created Date", "Last Updated"))) {

            for (InventoryStock item : inventoryItems) {
                csvPrinter.printRecord(
                    item.getProductId(),
                    item.getProductName(),
                    item.getModelname() != null ? item.getModelname() : "",
                    item.getPricePerQuantity() != null ? String.format("%.2f", item.getPricePerQuantity()) : "",
                    item.getUnit() != null ? item.getUnit() : "",
                    item.getTotalPrice() != null ? String.format("%.2f", item.getTotalPrice()) : "",
                    item.getStatus() != null ? item.getStatus() : "",
                    item.getCreatedDate() != null ? item.getCreatedDate().format(DATE_FORMATTER) : "",
                    item.getUpdatedDate() != null ? item.getUpdatedDate().format(DATE_FORMATTER) : ""
                );
            }

            csvPrinter.flush();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to export inventory to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Generate CSV filename with timestamp
     */
    public String generateCsvFilename() {
        String timestamp = java.time.LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return "inventory_export_" + timestamp + ".csv";
    }
}