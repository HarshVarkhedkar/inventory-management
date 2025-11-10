package com.inventory.app.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.inventory.app.model.InventoryStock;

@DisplayName("CSV Export Service Tests")
class CsvExportServiceTest {

    private CsvExportService csvExportService;
    private InventoryStock testItem1;
    private InventoryStock testItem2;

    @BeforeEach
    void setUp() {
        csvExportService = new CsvExportService();

        testItem1 = new InventoryStock();
        testItem1.setProductId(1L);
        testItem1.setProductName("Laptop");
        testItem1.setModelname("Dell XPS 15");
        testItem1.setPricePerQuantity(75000.0);
        testItem1.setUnit(10);
        testItem1.setTotalPrice(750000.0);
        testItem1.setStatus("Available");
        testItem1.setCreatedDate(LocalDateTime.now());
        testItem1.setUpdatedDate(LocalDateTime.now());

        testItem2 = new InventoryStock();
        testItem2.setProductId(2L);
        testItem2.setProductName("Mouse");
        testItem2.setModelname("Logitech MX Master");
        testItem2.setPricePerQuantity(6500.0);
        testItem2.setUnit(25);
        testItem2.setTotalPrice(162500.0);
        testItem2.setStatus("Available");
        testItem2.setCreatedDate(LocalDateTime.now());
        testItem2.setUpdatedDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Test 1: Export To CSV - Should Generate Valid CSV Data")
    void testExportToCsv_GeneratesValidCsvData() {
        List<InventoryStock> items = Arrays.asList(testItem1, testItem2);

        byte[] csvData = csvExportService.exportInventoryToCsv(items);

        assertThat(csvData).isNotNull();
        assertThat(csvData.length).isGreaterThan(0);

        String csvContent = new String(csvData);
        assertThat(csvContent).contains("Product ID");
        assertThat(csvContent).contains("Product Name");
        assertThat(csvContent).contains("Laptop");
        assertThat(csvContent).contains("Mouse");
        assertThat(csvContent).contains("Dell XPS 15");
        assertThat(csvContent).contains("Logitech MX Master");
    }

    @Test
    @DisplayName("Test 2: Export To CSV - Should Include All Headers")
    void testExportToCsv_IncludesAllHeaders() {
        List<InventoryStock> items = Arrays.asList(testItem1);

        byte[] csvData = csvExportService.exportInventoryToCsv(items);
        String csvContent = new String(csvData);

        assertThat(csvContent).contains("Product ID");
        assertThat(csvContent).contains("Product Name");
        assertThat(csvContent).contains("Model Name");
        assertThat(csvContent).contains("Price Per Unit");
        assertThat(csvContent).contains("Unit Stock");
        assertThat(csvContent).contains("Total Price");
        assertThat(csvContent).contains("Status");
        assertThat(csvContent).contains("Created Date");
        assertThat(csvContent).contains("Last Updated");
    }

    @Test
    @DisplayName("Test 3: Export To CSV - Should Handle Empty List")
    void testExportToCsv_HandlesEmptyList() {
        List<InventoryStock> emptyList = Arrays.asList();

        byte[] csvData = csvExportService.exportInventoryToCsv(emptyList);
        String csvContent = new String(csvData);

        assertThat(csvData).isNotNull();
        assertThat(csvContent).contains("Product ID");
        assertThat(csvContent.split("\n")).hasSize(1); // Only header
    }

    @Test
    @DisplayName("Test 4: Export To CSV - Should Handle Null Fields")
    void testExportToCsv_HandlesNullFields() {
        InventoryStock itemWithNulls = new InventoryStock();
        itemWithNulls.setProductId(3L);
        itemWithNulls.setProductName("Keyboard");
        itemWithNulls.setModelname(null);
        itemWithNulls.setPricePerQuantity(2500.0);
        itemWithNulls.setUnit(15);
        itemWithNulls.setTotalPrice(null);
        itemWithNulls.setStatus(null);

        List<InventoryStock> items = Arrays.asList(itemWithNulls);

        byte[] csvData = csvExportService.exportInventoryToCsv(items);
        String csvContent = new String(csvData);

        assertThat(csvData).isNotNull();
        assertThat(csvContent).contains("Keyboard");
        assertThat(csvContent).contains("2500.00");
    }

    @Test
    @DisplayName("Test 5: Export To CSV - Should Format Prices Correctly")
    void testExportToCsv_FormatsNumbersCorrectly() {
        List<InventoryStock> items = Arrays.asList(testItem1);

        byte[] csvData = csvExportService.exportInventoryToCsv(items);
        String csvContent = new String(csvData);

        assertThat(csvContent).contains("75000.00");
        assertThat(csvContent).contains("750000.00");
    }

    @Test
    @DisplayName("Test 6: Export To CSV - Should Handle Multiple Items")
    void testExportToCsv_HandlesMultipleItems() {
        List<InventoryStock> items = Arrays.asList(testItem1, testItem2);

        byte[] csvData = csvExportService.exportInventoryToCsv(items);
        String csvContent = new String(csvData);
        String[] lines = csvContent.split("\n");

        assertThat(lines).hasSizeGreaterThanOrEqualTo(3); // Header + 2 items
    }

    @Test
    @DisplayName("Test 7: Generate Filename - Should Create Valid Filename")
    void testGenerateFilename_CreatesValidFilename() {
        String filename = csvExportService.generateCsvFilename();

        assertThat(filename).isNotNull();
        assertThat(filename).startsWith("inventory_export_");
        assertThat(filename).endsWith(".csv");
        assertThat(filename).matches("inventory_export_\\d{8}_\\d{6}\\.csv");
    }

    @Test
    @DisplayName("Test 8: Generate Filename - Should Create Unique Filenames")
    void testGenerateFilename_CreatesUniqueFilenames() throws InterruptedException {
        String filename1 = csvExportService.generateCsvFilename();
        Thread.sleep(1000); // Wait 1 second
        String filename2 = csvExportService.generateCsvFilename();

        assertThat(filename1).isNotEqualTo(filename2);
    }

    @Test
    @DisplayName("Test 9: Export To CSV - Should Handle Special Characters in Product Names")
    void testExportToCsv_HandlesSpecialCharacters() {
        InventoryStock itemWithSpecialChars = new InventoryStock();
        itemWithSpecialChars.setProductId(4L);
        itemWithSpecialChars.setProductName("Laptop, \"Premium\" Edition");
        itemWithSpecialChars.setModelname("HP Envy");
        itemWithSpecialChars.setPricePerQuantity(85000.0);
        itemWithSpecialChars.setUnit(5);
        itemWithSpecialChars.setTotalPrice(425000.0);
        itemWithSpecialChars.setStatus("Available");

        List<InventoryStock> items = Arrays.asList(itemWithSpecialChars);

        byte[] csvData = csvExportService.exportInventoryToCsv(items);
        
        assertThat(csvData).isNotNull();
        assertThat(csvData.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Test 10: Export To CSV - Should Handle Large Datasets")
    void testExportToCsv_HandlesLargeDatasets() {
        List<InventoryStock> largeList = new java.util.ArrayList<>();
        
        for (int i = 1; i <= 100; i++) {
            InventoryStock item = new InventoryStock();
            item.setProductId((long) i);
            item.setProductName("Product " + i);
            item.setModelname("Model " + i);
            item.setPricePerQuantity(1000.0 * i);
            item.setUnit(i);
            item.setTotalPrice(1000.0 * i * i);
            item.setStatus("Available");
            item.setCreatedDate(LocalDateTime.now());
            item.setUpdatedDate(LocalDateTime.now());
            largeList.add(item);
        }

        byte[] csvData = csvExportService.exportInventoryToCsv(largeList);
        String csvContent = new String(csvData);
        String[] lines = csvContent.split("\n");

        assertThat(csvData).isNotNull();
        assertThat(lines).hasSizeGreaterThanOrEqualTo(101); // Header + 100 items
    }
}