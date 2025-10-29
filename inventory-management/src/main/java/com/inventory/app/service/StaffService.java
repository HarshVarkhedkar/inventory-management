package com.inventory.app.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.app.model.Staff;
import com.inventory.app.repository.StaffRepository;

@Service
public class StaffService {

    @Autowired
    private StaffRepository repo;

    // Get all staff members
    public List<Staff> getAllStaff() {
        return repo.findAll();
    }

    // Get staff by ID
    public Staff getStaffById(Long id) {
        Optional<Staff> staff = repo.findById(id);
        if (staff.isEmpty()) {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
        return staff.get();
    }

    // Get staff by email
    public Staff getStaffByEmail(String email) {
        Staff staff = repo.findByEmail(email);
        if (staff == null) {
            throw new RuntimeException("Staff member not found with email: " + email);
        }
        return staff;
    }

    // Get staff by department
    public List<Staff> getStaffByDepartment(String department) {
        return repo.findByDepartment(department);
    }

    // Get staff by status
    public List<Staff> getStaffByStatus(String status) {
        return repo.findByStatus(status);
    }

    // Add new staff member
    @Transactional
    public Staff addStaff(Staff staff) {
        // Validate input
        if (staff.getName() == null || staff.getName().trim().isEmpty()) {
            throw new RuntimeException("Staff name is required");
        }
        if (staff.getEmail() == null || staff.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Staff email is required");
        }
        
        // Check if email already exists
        if (repo.existsByEmail(staff.getEmail())) {
            throw new RuntimeException("Email already exists: " + staff.getEmail());
        }
        
        // Validate email format (basic validation)
        if (!staff.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("Invalid email format");
        }
        
        // Validate phone number if provided
        if (staff.getPhoneNumber() != null && !staff.getPhoneNumber().trim().isEmpty()) {
            if (!staff.getPhoneNumber().matches("^[0-9]{10}$")) {
                throw new RuntimeException("Phone number must be 10 digits");
            }
        }
        
        return repo.save(staff);
    }

    // Update staff member
    @Transactional
    public Staff updateStaff(Long id, Staff newStaff) {
        Optional<Staff> optionalStaff = repo.findById(id);
        
        if (optionalStaff.isEmpty()) {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
        
        Staff existing = optionalStaff.get();
        
        // Update only non-null fields
        if (newStaff.getName() != null && !newStaff.getName().trim().isEmpty()) {
            existing.setName(newStaff.getName());
        }
        
        if (newStaff.getEmail() != null && !newStaff.getEmail().trim().isEmpty()) {
            // Check if new email already exists (excluding current staff)
            Staff staffWithEmail = repo.findByEmail(newStaff.getEmail());
            if (staffWithEmail != null && !staffWithEmail.getId().equals(id)) {
                throw new RuntimeException("Email already exists: " + newStaff.getEmail());
            }
            
            // Validate email format
            if (!newStaff.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new RuntimeException("Invalid email format");
            }
            existing.setEmail(newStaff.getEmail());
        }
        
        if (newStaff.getDesignation() != null && !newStaff.getDesignation().trim().isEmpty()) {
            existing.setDesignation(newStaff.getDesignation());
        }
        
        if (newStaff.getDepartment() != null && !newStaff.getDepartment().trim().isEmpty()) {
            existing.setDepartment(newStaff.getDepartment());
        }
        
        if (newStaff.getRights() != null && !newStaff.getRights().trim().isEmpty()) {
            existing.setRights(newStaff.getRights());
        }
        
        if (newStaff.getPhoneNumber() != null && !newStaff.getPhoneNumber().trim().isEmpty()) {
            // Validate phone number
            if (!newStaff.getPhoneNumber().matches("^[0-9]{10}$")) {
                throw new RuntimeException("Phone number must be 10 digits");
            }
            existing.setPhoneNumber(newStaff.getPhoneNumber());
        }
        
        if (newStaff.getStatus() != null && !newStaff.getStatus().trim().isEmpty()) {
            existing.setStatus(newStaff.getStatus());
        }
        
        // Save and return updated entity
        return repo.save(existing);
    }

    // Delete staff member
    @Transactional
    public void deleteStaff(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
        repo.deleteById(id);
    }
}