// File path: src/test/java/com/inventory/app/controller/InventoryStockControllerTest.java

package com.inventory.app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.app.model.InventoryStock;
import com.inventory.app.service.InventoryStockService;

@WebMvcTest(InventoryStockController.class)
@DisplayName("Inventory Stock Controller Tests")
class InventoryStockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InventoryStockService inventoryService;

    private InventoryStock testItem;
    private List<InventoryStock> itemList;

    @BeforeEach
    void setUp() {
        testItem = new InventoryStock();
        testItem.setProductId(1L);
        testItem.setProductName("Laptop");
        testItem.setPricePerQuantity(50000.0);
        testItem.setUnit(10);
        testItem.setTotalPrice(500000.0);
        testItem.setStatus("Available");
        testItem.setCreatedDate(LocalDateTime.now());
        testItem.setUpdatedDate(LocalDateTime.now());

        InventoryStock item2 = new InventoryStock();
        item2.setProductId(2L);
        item2.setProductName("Mouse");
        item2.setPricePerQuantity(500.0);
        item2.setUnit(50);
        item2.setTotalPrice(25000.0);
        item2.setStatus("Available");

        itemList = Arrays.asList(testItem, item2);
    }

    @Test
    @DisplayName("Test 1: GET /api/inventory/getAllItem - Should Return All Items")
    void testGetAllItems_Success() throws Exception {
        // Arrange
        when(inventoryService.getAllItems()).thenReturn(itemList);

        // Act & Assert
        mockMvc.perform(get("/api/inventory/getAllItem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productName").value("Laptop"))
                .andExpect(jsonPath("$[1].productName").value("Mouse"));
    }

    @Test
    @DisplayName("Test 2: GET /api/inventory/getAllItem - Should Return Empty List")
    void testGetAllItems_EmptyList() throws Exception {
        // Arrange
        when(inventoryService.getAllItems()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/inventory/getAllItem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Test 3: GET /api/inventory/getItemDetailsWithProductCode/{name} - Should Return Item")
    void testGetItemByName_Success() throws Exception {
        // Arrange
        when(inventoryService.getItemByProductName("Laptop")).thenReturn(testItem);

        // Act & Assert
        mockMvc.perform(get("/api/inventory/getItemDetailsWithProductCode/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.pricePerQuantity").value(50000.0))
                .andExpect(jsonPath("$.unit").value(10))
                .andExpect(jsonPath("$.totalPrice").value(500000.0));
    }

    @Test
    @DisplayName("Test 4: GET /api/inventory/getItemDetailsWithProductCode/{name} - Should Return Error When Not Found")
    void testGetItemByName_NotFound() throws Exception {
        // Arrange
        when(inventoryService.getItemByProductName(anyString())).thenThrow(
                new RuntimeException("Product not found with name: NonExistent"));

        // Act & Assert
        mockMvc.perform(get("/api/inventory/getItemDetailsWithProductCode/NonExistent"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 5: POST /api/inventory/addItem - Should Create New Item")
    void testAddItem_Success() throws Exception {
        // Arrange
        InventoryStock newItem = new InventoryStock();
        newItem.setProductName("Keyboard");
        newItem.setPricePerQuantity(1500.0);
        newItem.setUnit(20);

        when(inventoryService.addItem(any(InventoryStock.class))).thenReturn(testItem);

        // Act & Assert
        mockMvc.perform(post("/api/inventory/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newItem)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Laptop"));
    }

    @Test
    @DisplayName("Test 6: POST /api/inventory/addItem - Should Return Error For Invalid Data")
    void testAddItem_InvalidData() throws Exception {
        // Arrange
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("");
        invalidItem.setPricePerQuantity(1000.0);
        invalidItem.setUnit(5);

        when(inventoryService.addItem(any(InventoryStock.class))).thenThrow(
                new RuntimeException("Product name is required"));

        // Act & Assert
        mockMvc.perform(post("/api/inventory/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidItem)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 7: POST /api/inventory/addItem - Should Return Error For Null Price")
    void testAddItem_NullPrice() throws Exception {
        // Arrange
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("Monitor");
        invalidItem.setPricePerQuantity(null);
        invalidItem.setUnit(5);

        when(inventoryService.addItem(any(InventoryStock.class))).thenThrow(
                new RuntimeException("Price per quantity must be greater than 0"));

        // Act & Assert
        mockMvc.perform(post("/api/inventory/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidItem)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 8: POST /api/inventory/addItem - Should Return Error For Invalid Unit")
    void testAddItem_InvalidUnit() throws Exception {
        // Arrange
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("Monitor");
        invalidItem.setPricePerQuantity(5000.0);
        invalidItem.setUnit(0);

        when(inventoryService.addItem(any(InventoryStock.class))).thenThrow(
                new RuntimeException("Unit must be greater than 0"));

        // Act & Assert
        mockMvc.perform(post("/api/inventory/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidItem)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 9: PUT /api/inventory/updateItem/{id} - Should Update Item")
    void testUpdateItem_Success() throws Exception {
        // Arrange
        InventoryStock updatedItem = new InventoryStock();
        updatedItem.setProductName("Laptop Pro");
        updatedItem.setPricePerQuantity(60000.0);
        updatedItem.setUnit(15);

        when(inventoryService.updateItem(anyLong(), any(InventoryStock.class))).thenReturn(testItem);

        // Act & Assert
        mockMvc.perform(put("/api/inventory/updateItem/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedItem)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1));
    }

    @Test
    @DisplayName("Test 10: PUT /api/inventory/updateItem/{id} - Should Return Error When Not Found")
    void testUpdateItem_NotFound() throws Exception {
        // Arrange
        InventoryStock updatedItem = new InventoryStock();
        updatedItem.setProductName("Updated Product");

        when(inventoryService.updateItem(anyLong(), any(InventoryStock.class))).thenThrow(
                new RuntimeException("Item not found with id: 999"));

        // Act & Assert
        mockMvc.perform(put("/api/inventory/updateItem/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedItem)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 11: PUT /api/inventory/updateItem/{id} - Should Partially Update Item")
    void testUpdateItem_PartialUpdate() throws Exception {
        // Arrange
        InventoryStock partialUpdate = new InventoryStock();
        partialUpdate.setUnit(25);

        when(inventoryService.updateItem(anyLong(), any(InventoryStock.class))).thenReturn(testItem);

        // Act & Assert
        mockMvc.perform(put("/api/inventory/updateItem/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(partialUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1));
    }

    @Test
    @DisplayName("Test 12: DELETE /api/inventory/deleteItem/{id} - Should Delete Item")
    void testDeleteItem_Success() throws Exception {
        // Arrange
        doNothing().when(inventoryService).deleteItem(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/inventory/deleteItem/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Item deleted successfully!"));
    }

    @Test
    @DisplayName("Test 13: DELETE /api/inventory/deleteItem/{id} - Should Return Error When Not Found")
    void testDeleteItem_NotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Item not found with id: 999"))
                .when(inventoryService).deleteItem(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/inventory/deleteItem/999"))
                .andExpect(status().isInternalServerError());
    }
}