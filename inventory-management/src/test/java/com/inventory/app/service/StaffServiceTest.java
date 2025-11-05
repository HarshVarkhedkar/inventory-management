// File path: src/test/java/com/inventory/app/service/StaffServiceTest.java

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

import com.inventory.app.model.Staff;
import com.inventory.app.repository.StaffRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Staff Service Tests")
class StaffServiceTest {

    @Mock
    private StaffRepository staffRepository;

    @InjectMocks
    private StaffService staffService;

    private Staff testStaff1;
    private Staff testStaff2;

    @BeforeEach
    void setUp() {
        // Initialize test data
        testStaff1 = new Staff();
        testStaff1.setId(1L);
        testStaff1.setName("John Doe");
        testStaff1.setEmail("john.doe@example.com");
        testStaff1.setDesignation("Manager");
        testStaff1.setDepartment("IT");
        testStaff1.setRights("Admin");
        testStaff1.setPhoneNumber("9876543210");
        testStaff1.setStatus("Active");
        testStaff1.setCreatedDate(LocalDateTime.now());
        testStaff1.setUpdatedDate(LocalDateTime.now());

        testStaff2 = new Staff();
        testStaff2.setId(2L);
        testStaff2.setName("Jane Smith");
        testStaff2.setEmail("jane.smith@example.com");
        testStaff2.setDesignation("Developer");
        testStaff2.setDepartment("IT");
        testStaff2.setRights("User");
        testStaff2.setPhoneNumber("9876543211");
        testStaff2.setStatus("Active");
        testStaff2.setCreatedDate(LocalDateTime.now());
        testStaff2.setUpdatedDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Test 1: Get All Staff - Should Return List of All Staff Members")
    void testGetAllStaff_ReturnsListOfStaff() {
        // Arrange
        List<Staff> staffList = Arrays.asList(testStaff1, testStaff2);
        when(staffRepository.findAll()).thenReturn(staffList);

        // Act
        List<Staff> result = staffService.getAllStaff();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(testStaff1, testStaff2);
        verify(staffRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test 2: Get All Staff - Should Return Empty List When No Staff Exists")
    void testGetAllStaff_ReturnsEmptyList() {
        // Arrange
        when(staffRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Staff> result = staffService.getAllStaff();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(staffRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test 3: Get Staff By ID - Should Return Staff When ID Exists")
    void testGetStaffById_Success() {
        // Arrange
        when(staffRepository.findById(1L)).thenReturn(Optional.of(testStaff1));

        // Act
        Staff result = staffService.getStaffById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        verify(staffRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Test 4: Get Staff By ID - Should Throw Exception When ID Not Found")
    void testGetStaffById_ThrowsException() {
        // Arrange
        when(staffRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> staffService.getStaffById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Staff member not found with id: 999");
        verify(staffRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Test 5: Get Staff By Email - Should Return Staff When Email Exists")
    void testGetStaffByEmail_Success() {
        // Arrange
        when(staffRepository.findByEmail("john.doe@example.com")).thenReturn(testStaff1);

        // Act
        Staff result = staffService.getStaffByEmail("john.doe@example.com");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(result.getName()).isEqualTo("John Doe");
        verify(staffRepository, times(1)).findByEmail("john.doe@example.com");
    }

    @Test
    @DisplayName("Test 6: Get Staff By Email - Should Throw Exception When Email Not Found")
    void testGetStaffByEmail_ThrowsException() {
        // Arrange
        when(staffRepository.findByEmail(anyString())).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> staffService.getStaffByEmail("nonexistent@example.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Staff member not found with email");
        verify(staffRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    @DisplayName("Test 7: Get Staff By Department - Should Return List of Staff in Department")
    void testGetStaffByDepartment_Success() {
        // Arrange
        List<Staff> itStaff = Arrays.asList(testStaff1, testStaff2);
        when(staffRepository.findByDepartment("IT")).thenReturn(itStaff);

        // Act
        List<Staff> result = staffService.getStaffByDepartment("IT");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(staff -> "IT".equals(staff.getDepartment()));
        verify(staffRepository, times(1)).findByDepartment("IT");
    }

    @Test
    @DisplayName("Test 8: Get Staff By Status - Should Return List of Staff with Given Status")
    void testGetStaffByStatus_Success() {
        // Arrange
        List<Staff> activeStaff = Arrays.asList(testStaff1, testStaff2);
        when(staffRepository.findByStatus("Active")).thenReturn(activeStaff);

        // Act
        List<Staff> result = staffService.getStaffByStatus("Active");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(staff -> "Active".equals(staff.getStatus()));
        verify(staffRepository, times(1)).findByStatus("Active");
    }

    @Test
    @DisplayName("Test 9: Add Staff - Should Successfully Create New Staff Member")
    void testAddStaff_Success() {
        // Arrange
        Staff newStaff = new Staff();
        newStaff.setName("Alice Johnson");
        newStaff.setEmail("alice@example.com");
        newStaff.setPhoneNumber("9876543212");

        when(staffRepository.existsByEmail(anyString())).thenReturn(false);
        when(staffRepository.save(any(Staff.class))).thenReturn(newStaff);

        // Act
        Staff result = staffService.addStaff(newStaff);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Alice Johnson");
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        verify(staffRepository, times(1)).existsByEmail("alice@example.com");
        verify(staffRepository, times(1)).save(newStaff);
    }

    @Test
    @DisplayName("Test 10: Add Staff - Should Throw Exception When Name is Empty")
    void testAddStaff_ThrowsExceptionForEmptyName() {
        // Arrange
        Staff invalidStaff = new Staff();
        invalidStaff.setName("");
        invalidStaff.setEmail("test@example.com");

        // Act & Assert
        assertThatThrownBy(() -> staffService.addStaff(invalidStaff))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Staff name is required");
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 11: Add Staff - Should Throw Exception When Email is Empty")
    void testAddStaff_ThrowsExceptionForEmptyEmail() {
        // Arrange
        Staff invalidStaff = new Staff();
        invalidStaff.setName("John Doe");
        invalidStaff.setEmail("");

        // Act & Assert
        assertThatThrownBy(() -> staffService.addStaff(invalidStaff))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Staff email is required");
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 12: Add Staff - Should Throw Exception When Email Already Exists")
    void testAddStaff_ThrowsExceptionForDuplicateEmail() {
        // Arrange
        Staff newStaff = new Staff();
        newStaff.setName("John Doe");
        newStaff.setEmail("john.doe@example.com");

        when(staffRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> staffService.addStaff(newStaff))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email already exists");
        verify(staffRepository, times(1)).existsByEmail("john.doe@example.com");
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 13: Add Staff - Should Throw Exception For Invalid Email Format")
    void testAddStaff_ThrowsExceptionForInvalidEmail() {
        // Arrange
        Staff invalidStaff = new Staff();
        invalidStaff.setName("John Doe");
        invalidStaff.setEmail("invalid-email");

        when(staffRepository.existsByEmail(anyString())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> staffService.addStaff(invalidStaff))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid email format");
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 14: Add Staff - Should Throw Exception For Invalid Phone Number")
    void testAddStaff_ThrowsExceptionForInvalidPhone() {
        // Arrange
        Staff invalidStaff = new Staff();
        invalidStaff.setName("John Doe");
        invalidStaff.setEmail("john@example.com");
        invalidStaff.setPhoneNumber("123"); // Invalid - less than 10 digits

        when(staffRepository.existsByEmail(anyString())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> staffService.addStaff(invalidStaff))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Phone number must be 10 digits");
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 15: Update Staff - Should Successfully Update Existing Staff Member")
    void testUpdateStaff_Success() {
        // Arrange
        Staff updatedInfo = new Staff();
        updatedInfo.setName("John Updated");
        updatedInfo.setDesignation("Senior Manager");
        updatedInfo.setDepartment("HR");

        when(staffRepository.findById(1L)).thenReturn(Optional.of(testStaff1));
        when(staffRepository.save(any(Staff.class))).thenReturn(testStaff1);

        // Act
        Staff result = staffService.updateStaff(1L, updatedInfo);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("John Updated");
        assertThat(result.getDesignation()).isEqualTo("Senior Manager");
        verify(staffRepository, times(1)).findById(1L);
        verify(staffRepository, times(1)).save(testStaff1);
    }

    @Test
    @DisplayName("Test 16: Update Staff - Should Throw Exception When Staff Not Found")
    void testUpdateStaff_ThrowsExceptionForNotFound() {
        // Arrange
        Staff updatedInfo = new Staff();
        updatedInfo.setName("Updated Name");

        when(staffRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> staffService.updateStaff(999L, updatedInfo))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Staff member not found with id: 999");
        verify(staffRepository, times(1)).findById(999L);
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 17: Update Staff - Should Throw Exception For Duplicate Email")
    void testUpdateStaff_ThrowsExceptionForDuplicateEmail() {
        // Arrange
        Staff updatedInfo = new Staff();
        updatedInfo.setEmail("jane.smith@example.com"); // Already exists

        when(staffRepository.findById(1L)).thenReturn(Optional.of(testStaff1));
        when(staffRepository.findByEmail("jane.smith@example.com")).thenReturn(testStaff2);

        // Act & Assert
        assertThatThrownBy(() -> staffService.updateStaff(1L, updatedInfo))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email already exists");
        verify(staffRepository, times(0)).save(any());
    }

    @Test
    @DisplayName("Test 18: Update Staff - Should Allow Same Email For Same Staff")
    void testUpdateStaff_AllowsSameEmailForSameStaff() {
        // Arrange
        Staff updatedInfo = new Staff();
        updatedInfo.setEmail("john.doe@example.com"); // Same email
        updatedInfo.setName("John Updated");

        when(staffRepository.findById(1L)).thenReturn(Optional.of(testStaff1));
        when(staffRepository.findByEmail("john.doe@example.com")).thenReturn(testStaff1);
        when(staffRepository.save(any(Staff.class))).thenReturn(testStaff1);

        // Act
        Staff result = staffService.updateStaff(1L, updatedInfo);

        // Assert
        assertThat(result).isNotNull();
        verify(staffRepository, times(1)).save(testStaff1);
    }

    @Test
    @DisplayName("Test 19: Delete Staff - Should Successfully Delete Staff Member")
    void testDeleteStaff_Success() {
        // Arrange
        when(staffRepository.existsById(1L)).thenReturn(true);

        // Act
        staffService.deleteStaff(1L);

        // Assert
        verify(staffRepository, times(1)).existsById(1L);
        verify(staffRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Test 20: Delete Staff - Should Throw Exception When Staff Not Found")
    void testDeleteStaff_ThrowsExceptionForNotFound() {
        // Arrange
        when(staffRepository.existsById(anyLong())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> staffService.deleteStaff(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Staff member not found with id: 999");
        verify(staffRepository, times(1)).existsById(999L);
        verify(staffRepository, times(0)).deleteById(anyLong());
    }
}