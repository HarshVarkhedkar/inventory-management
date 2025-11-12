// File: src/main/java/com/inventory/app/repository/StaffRepository.java

package com.inventory.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventory.app.model.Staff;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    
    // Find staff by email
    Staff findByEmail(String email);
    
    // Find staff by phone number
    Staff findByPhoneNumber(String phoneNumber);
    
    // Find staff by department
    List<Staff> findByDepartment(String department);
    
    // Find staff by status
    List<Staff> findByStatus(String status);
    
    // Check if email exists
    boolean existsByEmail(String email);
}