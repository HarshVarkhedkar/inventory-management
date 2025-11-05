// File path: src/test/java/com/inventory/app/controller/StaffControllerTest.java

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
import com.inventory.app.model.Staff;
import com.inventory.app.service.StaffService;

@WebMvcTest(StaffController.class)
@DisplayName("Staff Controller Tests")
class StaffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StaffService staffService;

    private Staff testStaff;
    private List<Staff> staffList;

    @BeforeEach
    void setUp() {
        testStaff = new Staff();
        testStaff.setId(1L);
        testStaff.setName("John Doe");
        testStaff.setEmail("john.doe@example.com");
        testStaff.setDesignation("Manager");
        testStaff.setDepartment("IT");
        testStaff.setRights("Admin");
        testStaff.setPhoneNumber("9876543210");
        testStaff.setStatus("Active");
        testStaff.setCreatedDate(LocalDateTime.now());
        testStaff.setUpdatedDate(LocalDateTime.now());

        Staff staff2 = new Staff();
        staff2.setId(2L);
        staff2.setName("Jane Smith");
        staff2.setEmail("jane@example.com");
        staff2.setDepartment("IT");
        staff2.setStatus("Active");

        staffList = Arrays.asList(testStaff, staff2);
    }

    @Test
    @DisplayName("Test 1: GET /api/staff/getAllStaff - Should Return All Staff")
    void testGetAllStaff_Success() throws Exception {
        // Arrange
        when(staffService.getAllStaff()).thenReturn(staffList);

        // Act & Assert
        mockMvc.perform(get("/api/staff/getAllStaff"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[1].name").value("Jane Smith"));
    }

    @Test
    @DisplayName("Test 2: GET /api/staff/getStaffById/{id} - Should Return Staff By ID")
    void testGetStaffById_Success() throws Exception {
        // Arrange
        when(staffService.getStaffById(1L)).thenReturn(testStaff);

        // Act & Assert
        mockMvc.perform(get("/api/staff/getStaffById/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.department").value("IT"));
    }

    @Test
    @DisplayName("Test 3: GET /api/staff/getStaffById/{id} - Should Return 500 When Not Found")
    void testGetStaffById_NotFound() throws Exception {
        // Arrange
        when(staffService.getStaffById(anyLong())).thenThrow(
                new RuntimeException("Staff member not found with id: 999"));

        // Act & Assert
        mockMvc.perform(get("/api/staff/getStaffById/999"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 4: GET /api/staff/getStaffByEmail/{email} - Should Return Staff By Email")
    void testGetStaffByEmail_Success() throws Exception {
        // Arrange
        when(staffService.getStaffByEmail("john.doe@example.com")).thenReturn(testStaff);

        // Act & Assert
        mockMvc.perform(get("/api/staff/getStaffByEmail/john.doe@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    @DisplayName("Test 5: GET /api/staff/getStaffByDepartment/{department} - Should Return Staff List")
    void testGetStaffByDepartment_Success() throws Exception {
        // Arrange
        when(staffService.getStaffByDepartment("IT")).thenReturn(staffList);

        // Act & Assert
        mockMvc.perform(get("/api/staff/getStaffByDepartment/IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Test 6: GET /api/staff/getStaffByStatus/{status} - Should Return Staff List")
    void testGetStaffByStatus_Success() throws Exception {
        // Arrange
        when(staffService.getStaffByStatus("Active")).thenReturn(staffList);

        // Act & Assert
        mockMvc.perform(get("/api/staff/getStaffByStatus/Active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Test 7: POST /api/staff/addStaff - Should Create New Staff")
    void testAddStaff_Success() throws Exception {
        // Arrange
        Staff newStaff = new Staff();
        newStaff.setName("Alice Johnson");
        newStaff.setEmail("alice@example.com");
        newStaff.setPhoneNumber("9876543212");

        when(staffService.addStaff(any(Staff.class))).thenReturn(testStaff);

        // Act & Assert
        mockMvc.perform(post("/api/staff/addStaff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStaff)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    @DisplayName("Test 8: POST /api/staff/addStaff - Should Return Error For Invalid Data")
    void testAddStaff_InvalidData() throws Exception {
        // Arrange
        Staff invalidStaff = new Staff();
        invalidStaff.setName("");
        invalidStaff.setEmail("invalid@example.com");

        when(staffService.addStaff(any(Staff.class))).thenThrow(
                new RuntimeException("Staff name is required"));

        // Act & Assert
        mockMvc.perform(post("/api/staff/addStaff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidStaff)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 9: PUT /api/staff/updateStaff/{id} - Should Update Staff")
    void testUpdateStaff_Success() throws Exception {
        // Arrange
        Staff updatedStaff = new Staff();
        updatedStaff.setName("John Updated");
        updatedStaff.setDesignation("Senior Manager");

        when(staffService.updateStaff(anyLong(), any(Staff.class))).thenReturn(testStaff);

        // Act & Assert
        mockMvc.perform(put("/api/staff/updateStaff/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStaff)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Test 10: PUT /api/staff/updateStaff/{id} - Should Return Error When Not Found")
    void testUpdateStaff_NotFound() throws Exception {
        // Arrange
        Staff updatedStaff = new Staff();
        updatedStaff.setName("Updated Name");

        when(staffService.updateStaff(anyLong(), any(Staff.class))).thenThrow(
                new RuntimeException("Staff member not found with id: 999"));

        // Act & Assert
        mockMvc.perform(put("/api/staff/updateStaff/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStaff)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Test 11: DELETE /api/staff/deleteStaff/{id} - Should Delete Staff")
    void testDeleteStaff_Success() throws Exception {
        // Arrange
        doNothing().when(staffService).deleteStaff(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/staff/deleteStaff/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Staff member deleted successfully!"));
    }

    @Test
    @DisplayName("Test 12: DELETE /api/staff/deleteStaff/{id} - Should Return Error When Not Found")
    void testDeleteStaff_NotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Staff member not found with id: 999"))
                .when(staffService).deleteStaff(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/staff/deleteStaff/999"))
                .andExpect(status().isInternalServerError());
    }
}