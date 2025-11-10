// File path: src/main/java/com/inventory/app/repository/OrderRepository.java

package com.inventory.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventory.app.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by product name
    List<Order> findByProductName(String productName);
    
    // Find orders by customer email
    List<Order> findByCustomerEmail(String customerEmail);
    
    // Find orders by status
    List<Order> findByOrderStatus(String orderStatus);
    
    // Find orders by product name and model name
    List<Order> findByProductNameAndModelName(String productName, String modelName);
}