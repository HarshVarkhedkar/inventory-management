package com.inventory.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.inventory.app.model.Staff;

public interface StaffRepository extends JpaRepository<Staff, Long> {
}
