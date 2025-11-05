package com.inventory.app.integration;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.app.model.Staff;
import com.inventory.app.repository.StaffRepository;
import com.inventory.app.service.StaffService;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Staff Integration Tests")
class StaffIntegrationTest {

    @Autowired
    private StaffService staffService;

    @Autowired
    private StaffRepository staffRepository;

    @BeforeEach
    void setUp() {
        staffRepository.deleteAll();
    }

    @Test
    @DisplayName("Integration Test 1: Full CRUD Operations For Staff")
    void testFullCrudOperations() {
        // Create
        Staff staff = new Staff();
        staff.setName("Integration Test User");
        staff.setEmail("integration@test.com");
        staff.setDesignation("Tester");
        staff.setDepartment("QA");
        staff.setPhoneNumber("9876543210");

        Staff saved = staffService.addStaff(staff);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo("Active");

        // Read
        Staff retrieved = staffService.getStaffById(saved.getId());
        assertThat(retrieved.getName()).isEqualTo("Integration Test User");

        // Update
        Staff updateInfo = new Staff();
        updateInfo.setDesignation("Senior Tester");
        Staff updated = staffService.updateStaff(saved.getId(), updateInfo);
        assertThat(updated.getDesignation()).isEqualTo("Senior Tester");

        // Delete
        staffService.deleteStaff(saved.getId());
        List<Staff> allStaff = staffService.getAllStaff();
        assertThat(allStaff).isEmpty();
    }

    @Test
    @DisplayName("Integration Test 2: Search Operations Work Correctly")
    void testSearchOperations() {
        // Setup test data
        Staff staff1 = new Staff();
        staff1.setName("John IT");
        staff1.setEmail("john.it@test.com");
        staff1.setDepartment("IT");
        staff1.setPhoneNumber("9876543210");
        staffService.addStaff(staff1);

        Staff staff2 = new Staff();
        staff2.setName("Jane HR");
        staff2.setEmail("jane.hr@test.com");
        staff2.setDepartment("HR");
        staff2.setPhoneNumber("9876543211");
        staffService.addStaff(staff2);

        // Test department search
        List<Staff> itStaff = staffService.getStaffByDepartment("IT");
        assertThat(itStaff).hasSize(1);
        assertThat(itStaff.get(0).getName()).isEqualTo("John IT");

        // Test email search
        Staff foundByEmail = staffService.getStaffByEmail("jane.hr@test.com");
        assertThat(foundByEmail.getName()).isEqualTo("Jane HR");

        // Test status search
        List<Staff> activeStaff = staffService.getStaffByStatus("Active");
        assertThat(activeStaff).hasSize(2);
    }
}
