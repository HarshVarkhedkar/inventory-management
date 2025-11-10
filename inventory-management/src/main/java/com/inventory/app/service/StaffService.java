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

    public List<Staff> getAllStaff() {
        return repo.findAll();
    }

    public Staff getStaffById(Long id) {
        Optional<Staff> staff = repo.findById(id);
        if (staff.isEmpty()) {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
        return staff.get();
    }

    public Staff getStaffByEmail(String email) {
        Staff staff = repo.findByEmail(email);
        if (staff == null) {
            throw new RuntimeException("Staff member not found with email: " + email);
        }
        return staff;
    }

    public List<Staff> getStaffByDepartment(String department) {
        return repo.findByDepartment(department);
    }

    public List<Staff> getStaffByStatus(String status) {
        return repo.findByStatus(status);
    }

    @Transactional
    public Staff addStaff(Staff staff) {
        if (staff.getName() == null || staff.getName().trim().isEmpty()) {
            throw new RuntimeException("Staff name is required");
        }
        if (staff.getEmail() == null || staff.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Staff email is required");
        }
        
        if (repo.existsByEmail(staff.getEmail())) {
            throw new RuntimeException("Email already exists: " + staff.getEmail());
        }
        
        if (!staff.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("Invalid email format");
        }
        
        if (staff.getPhoneNumber() != null && !staff.getPhoneNumber().trim().isEmpty()) {
            if (!staff.getPhoneNumber().matches("^[0-9]{10}$")) {
                throw new RuntimeException("Phone number must be 10 digits");
            }
        }
        
        return repo.save(staff);
    }

    @Transactional
    public Staff updateStaff(Long id, Staff newStaff) {
        Optional<Staff> optionalStaff = repo.findById(id);
        
        if (optionalStaff.isEmpty()) {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
        
        Staff existing = optionalStaff.get();
        
        if (newStaff.getName() != null && !newStaff.getName().trim().isEmpty()) {
            existing.setName(newStaff.getName());
        }
        
        if (newStaff.getEmail() != null && !newStaff.getEmail().trim().isEmpty()) {
            Staff staffWithEmail = repo.findByEmail(newStaff.getEmail());
            if (staffWithEmail != null && !staffWithEmail.getId().equals(id)) {
                throw new RuntimeException("Email already exists: " + newStaff.getEmail());
            }
            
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
            if (!newStaff.getPhoneNumber().matches("^[0-9]{10}$")) {
                throw new RuntimeException("Phone number must be 10 digits");
            }
            existing.setPhoneNumber(newStaff.getPhoneNumber());
        }
        
        if (newStaff.getStatus() != null && !newStaff.getStatus().trim().isEmpty()) {
            existing.setStatus(newStaff.getStatus());
        }
        
        return repo.save(existing);
    }

    @Transactional
    public void deleteStaff(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
        repo.deleteById(id);
    }
}