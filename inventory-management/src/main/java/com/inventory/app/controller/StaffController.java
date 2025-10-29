package com.inventory.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.model.Staff;
import com.inventory.app.service.StaffService;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    @Autowired
    private StaffService service;

    // 1. Get all staff members
    @GetMapping("/getAllStaff")
    public List<Staff> getAllStaff() {
        return service.getAllStaff();
    }

    // 2. Get staff details by ID
    @GetMapping("/getStaffById/{id}")
    public Staff getStaffById(@PathVariable Long id) {
        return service.getStaffById(id);
    }

    // 3. Get staff details by email
    @GetMapping("/getStaffByEmail/{email}")
    public Staff getStaffByEmail(@PathVariable String email) {
        return service.getStaffByEmail(email);
    }

    // 4. Insert staff member
    @PostMapping("/addStaff")
    public Staff addStaff(@RequestBody Staff staff) {
        return service.addStaff(staff);
    }

    // 5. Update staff member
    @PutMapping("/updateStaff/{id}")
    public Staff updateStaff(@PathVariable Long id, @RequestBody Staff staff) {
        return service.updateStaff(id, staff);
    }

    // 6. Delete staff member
    @DeleteMapping("/deleteStaff/{id}")
    public String deleteStaff(@PathVariable Long id) {
        service.deleteStaff(id);
        return "Staff member deleted successfully!";
    }

    // 7. Get staff by department
    @GetMapping("/getStaffByDepartment/{department}")
    public List<Staff> getStaffByDepartment(@PathVariable String department) {
        return service.getStaffByDepartment(department);
    }

    // 8. Get staff by status
    @GetMapping("/getStaffByStatus/{status}")
    public List<Staff> getStaffByStatus(@PathVariable String status) {
        return service.getStaffByStatus(status);
    }
}