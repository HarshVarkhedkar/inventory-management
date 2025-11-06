package com.inventory.app.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.repository.InventoryStockRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Inventory Stock Service Tests")
class InventoryStockServiceTest {

    @Mock
    private InventoryStockRepository inventoryRepository;

    @InjectMocks
    private InventoryStockService inventoryService;

    private InventoryStock testItem1;
    private InventoryStock testItem2;

    @BeforeEach
    void setUp() {
        testItem1 = new InventoryStock();
        testItem1.setProductId(1L);
        testItem1.setProductName("Laptop");
        testItem1.setModelname("Dell XPS");
        testItem1.setPricePerQuantity(50000.0);
        testItem1.setUnit(10);
        testItem1.setTotalPrice(500000.0);
        testItem1.setStatus("Available");
        testItem1.setCreatedDate(LocalDateTime.now());
        testItem1.setUpdatedDate(LocalDateTime.now());

        testItem2 = new InventoryStock();
        testItem2.setProductId(2L);
        testItem2.setProductName("Mouse");
        testItem2.setModelname("Logitech M510");
        testItem2.setPricePerQuantity(500.0);
        testItem2.setUnit(50);
        testItem2.setTotalPrice(25000.0);
        testItem2.setStatus("Available");
        testItem2.setCreatedDate(LocalDateTime.now());
        testItem2.setUpdatedDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Test 1: Get All Items - Should Return List of All Inventory Items")
    void testGetAllItems_ReturnsListOfItems() {
        List<InventoryStock> itemList = Arrays.asList(testItem1, testItem2);
        when(inventoryRepository.findAll()).thenReturn(itemList);

        List<InventoryStock> result = inventoryService.getAllItems();

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(testItem1, testItem2);
        verify(inventoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test 2: Get All Items - Should Return Empty List When No Items Exist")
    void testGetAllItems_ReturnsEmptyList() {
        when(inventoryRepository.findAll()).thenReturn(Arrays.asList());

        List<InventoryStock> result = inventoryService.getAllItems();

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(inventoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test 3: Get Item By Product Name - Should Return Item When Name Exists")
    void testGetItemByProductName_Success() {
        when(inventoryRepository.findByProductName("Laptop")).thenReturn(testItem1);

        InventoryStock result = inventoryService.getItemByProductName("Laptop");

        assertThat(result).isNotNull();
        assertThat(result.getProductName()).isEqualTo("Laptop");
        assertThat(result.getPricePerQuantity()).isEqualTo(50000.0);
        assertThat(result.getUnit()).isEqualTo(10);
        verify(inventoryRepository, times(1)).findByProductName("Laptop");
    }

    @Test
    @DisplayName("Test 4: Get Item By Product Name - Should Throw Exception When Product Not Found")
    void testGetItemByProductName_ThrowsException() {
        when(inventoryRepository.findByProductName(anyString())).thenReturn(null);

        assertThatThrownBy(() -> inventoryService.getItemByProductName("NonExistent"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Product not found with name: NonExistent");
        verify(inventoryRepository, times(1)).findByProductName("NonExistent");
    }

    @Test
    @DisplayName("Test 5: Add Item - Should Successfully Create New Inventory Item")
    void testAddItem_Success() {
        InventoryStock newItem = new InventoryStock();
        newItem.setProductName("Keyboard");
        newItem.setModelname("Mechanical RGB");
        newItem.setPricePerQuantity(1500.0);
        newItem.setUnit(20);

        when(inventoryRepository.save(any(InventoryStock.class))).thenReturn(newItem);

        InventoryStock result = inventoryService.addItem(newItem);

        assertThat(result).isNotNull();
        assertThat(result.getProductName()).isEqualTo("Keyboard");
        assertThat(result.getPricePerQuantity()).isEqualTo(1500.0);
        assertThat(result.getUnit()).isEqualTo(20);
        verify(inventoryRepository, times(1)).save(newItem);
    }

    @Test
    @DisplayName("Test 6: Add Item - Should Throw Exception When Product Name is Empty")
    void testAddItem_ThrowsExceptionForEmptyName() {
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("");
        invalidItem.setPricePerQuantity(1000.0);
        invalidItem.setUnit(5);

        assertThatThrownBy(() -> inventoryService.addItem(invalidItem))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Product name is required");
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 7: Add Item - Should Throw Exception When Product Name is Null")
    void testAddItem_ThrowsExceptionForNullName() {
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName(null);
        invalidItem.setPricePerQuantity(1000.0);
        invalidItem.setUnit(5);

        assertThatThrownBy(() -> inventoryService.addItem(invalidItem))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Product name is required");
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 8: Add Item - Should Throw Exception When Price is Null")
    void testAddItem_ThrowsExceptionForNullPrice() {
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("Monitor");
        invalidItem.setPricePerQuantity(null);
        invalidItem.setUnit(5);

        assertThatThrownBy(() -> inventoryService.addItem(invalidItem))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Price per quantity must be greater than 0");
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 9: Add Item - Should Throw Exception When Price is Zero or Negative")
    void testAddItem_ThrowsExceptionForInvalidPrice() {
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("Monitor");
        invalidItem.setPricePerQuantity(0.0);
        invalidItem.setUnit(5);

        assertThatThrownBy(() -> inventoryService.addItem(invalidItem))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Price per quantity must be greater than 0");
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 10: Add Item - Should Throw Exception When Unit is Null")
    void testAddItem_ThrowsExceptionForNullUnit() {
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("Monitor");
        invalidItem.setPricePerQuantity(5000.0);
        invalidItem.setUnit(null);

        assertThatThrownBy(() -> inventoryService.addItem(invalidItem))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unit must be greater than 0");
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 11: Add Item - Should Throw Exception When Unit is Zero or Negative")
    void testAddItem_ThrowsExceptionForInvalidUnit() {
        InventoryStock invalidItem = new InventoryStock();
        invalidItem.setProductName("Monitor");
        invalidItem.setPricePerQuantity(5000.0);
        invalidItem.setUnit(0);

        assertThatThrownBy(() -> inventoryService.addItem(invalidItem))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unit must be greater than 0");
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 12: Update Item - Should Successfully Update Existing Item")
    void testUpdateItem_Success() {
        InventoryStock updatedInfo = new InventoryStock();
        updatedInfo.setProductName("Laptop Pro");
        updatedInfo.setPricePerQuantity(60000.0);
        updatedInfo.setUnit(15);
        updatedInfo.setStatus("In Stock");

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testItem1));
        when(inventoryRepository.save(any(InventoryStock.class))).thenReturn(testItem1);

        InventoryStock result = inventoryService.updateItem(1L, updatedInfo);

        assertThat(result).isNotNull();
        assertThat(result.getProductName()).isEqualTo("Laptop Pro");
        assertThat(result.getPricePerQuantity()).isEqualTo(60000.0);
        assertThat(result.getUnit()).isEqualTo(15);
        assertThat(result.getStatus()).isEqualTo("In Stock");
        verify(inventoryRepository, times(1)).findById(1L);
        verify(inventoryRepository, times(1)).save(testItem1);
    }

    @Test
    @DisplayName("Test 13: Update Item - Should Throw Exception When Item Not Found")
    void testUpdateItem_ThrowsExceptionForNotFound() {
        InventoryStock updatedInfo = new InventoryStock();
        updatedInfo.setProductName("Updated Product");

        when(inventoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.updateItem(999L, updatedInfo))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Item not found with id: 999");
        verify(inventoryRepository, times(1)).findById(999L);
        verify(inventoryRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 14: Update Item - Should Update Only Provided Fields")
    void testUpdateItem_UpdatesOnlyProvidedFields() {
        InventoryStock partialUpdate = new InventoryStock();
        partialUpdate.setUnit(25);

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testItem1));
        when(inventoryRepository.save(any(InventoryStock.class))).thenReturn(testItem1);

        InventoryStock result = inventoryService.updateItem(1L, partialUpdate);

        assertThat(result).isNotNull();
        assertThat(result.getUnit()).isEqualTo(25);
        assertThat(result.getProductName()).isEqualTo("Laptop");
        verify(inventoryRepository, times(1)).save(testItem1);
    }

    @Test
    @DisplayName("Test 15: Update Item - Should Not Update With Invalid Price")
    void testUpdateItem_DoesNotUpdateInvalidPrice() {
        InventoryStock invalidUpdate = new InventoryStock();
        invalidUpdate.setPricePerQuantity(-100.0);

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testItem1));
        when(inventoryRepository.save(any(InventoryStock.class))).thenReturn(testItem1);

        InventoryStock result = inventoryService.updateItem(1L, invalidUpdate);

        assertThat(result.getPricePerQuantity()).isEqualTo(50000.0);
        verify(inventoryRepository, times(1)).save(testItem1);
    }

    @Test
    @DisplayName("Test 16: Update Item - Should Not Update With Invalid Unit")
    void testUpdateItem_DoesNotUpdateInvalidUnit() {
        InventoryStock invalidUpdate = new InventoryStock();
        invalidUpdate.setUnit(-5);

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testItem1));
        when(inventoryRepository.save(any(InventoryStock.class))).thenReturn(testItem1);

        InventoryStock result = inventoryService.updateItem(1L, invalidUpdate);

        assertThat(result.getUnit()).isEqualTo(10);
        verify(inventoryRepository, times(1)).save(testItem1);
    }

    @Test
    @DisplayName("Test 17: Update Item - Should Update Status Successfully")
    void testUpdateItem_UpdatesStatus() {
        InventoryStock statusUpdate = new InventoryStock();
        statusUpdate.setStatus("Out of Stock");

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testItem1));
        when(inventoryRepository.save(any(InventoryStock.class))).thenReturn(testItem1);

        InventoryStock result = inventoryService.updateItem(1L, statusUpdate);

        assertThat(result.getStatus()).isEqualTo("Out of Stock");
        verify(inventoryRepository, times(1)).save(testItem1);
    }

    @Test
    @DisplayName("Test 18: Delete Item - Should Successfully Delete Inventory Item")
    void testDeleteItem_Success() {
        when(inventoryRepository.existsById(1L)).thenReturn(true);

        inventoryService.deleteItem(1L);

        verify(inventoryRepository, times(1)).existsById(1L);
        verify(inventoryRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Test 19: Delete Item - Should Throw Exception When Item Not Found")
    void testDeleteItem_ThrowsExceptionForNotFound() {
        when(inventoryRepository.existsById(anyLong())).thenReturn(false);

        assertThatThrownBy(() -> inventoryService.deleteItem(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Item not found with id: 999");
        verify(inventoryRepository, times(1)).existsById(999L);
        verify(inventoryRepository, times(0)).deleteById(anyLong());
    }

    @Test
    @DisplayName("Test 20: Total Price Calculation - Should Calculate Correctly")
    void testTotalPriceCalculation() {
        InventoryStock item = new InventoryStock();
        item.setProductName("Calculator");
        item.setPricePerQuantity(250.0);
        item.setUnit(40);
        item.onCreate();

        assertThat(item.getTotalPrice()).isEqualTo(10000.0);
    }
}