// File path: src/main/java/com/inventory/app/service/OrderService.java

package com.inventory.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.app.dto.OrderRequest;
import com.inventory.app.dto.OrderResponse;
import com.inventory.app.model.InventoryStock;
import com.inventory.app.model.Order;
import com.inventory.app.repository.InventoryStockRepository;
import com.inventory.app.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private InventoryStockRepository inventoryRepository;

    @Autowired
    private EmailService emailService;

    @Value("${inventory.low.stock.threshold:2}")
    private int lowStockThreshold;

    @Transactional
    public OrderResponse placeOrder(OrderRequest orderRequest) {
        // Validate request
        validateOrderRequest(orderRequest);

        InventoryStock inventoryItem = null;

        // Find inventory item by product name AND model name (if provided)
        if (orderRequest.getModelName() != null && !orderRequest.getModelName().trim().isEmpty()) {
            // Search by both product name and model name
            List<InventoryStock> items = inventoryRepository.findAll().stream()
                .filter(item -> {
                    boolean nameMatches = item.getProductName() != null && 
                                        item.getProductName().equalsIgnoreCase(orderRequest.getProductName());
                    boolean modelMatches = item.getModelname() != null && 
                                         item.getModelname().equalsIgnoreCase(orderRequest.getModelName().trim());
                    return nameMatches && modelMatches;
                })
                .collect(java.util.stream.Collectors.toList());
            
            if (items.isEmpty()) {
                return createErrorResponse(
                    "Product not found: " + orderRequest.getProductName() + " - " + orderRequest.getModelName(), 
                    orderRequest
                );
            } else if (items.size() > 1) {
                return createErrorResponse(
                    "Multiple products found with same name and model. Please contact support.", 
                    orderRequest
                );
            }
            inventoryItem = items.get(0);
        } else {
            // Search by product name only - get all matching items
            List<InventoryStock> items = inventoryRepository.findAll().stream()
                .filter(item -> item.getProductName() != null && 
                              item.getProductName().equalsIgnoreCase(orderRequest.getProductName()))
                .collect(java.util.stream.Collectors.toList());
            
            if (items.isEmpty()) {
                return createErrorResponse("Product not found: " + orderRequest.getProductName(), orderRequest);
            } else if (items.size() > 1) {
                String availableModels = items.stream()
                    .map(item -> item.getModelname() != null ? item.getModelname() : "N/A")
                    .distinct()
                    .collect(java.util.stream.Collectors.joining(", "));
                return createErrorResponse(
                    "Multiple products found with name '" + orderRequest.getProductName() + 
                    "'. Please specify model name. Available models: " + availableModels,
                    orderRequest
                );
            }
            inventoryItem = items.get(0);
        }

        Integer availableStock = inventoryItem.getUnit();
        Integer requestedQuantity = orderRequest.getQuantityOrdered();

        // Check if sufficient stock is available
        if (requestedQuantity > availableStock) {
            // Create order with INSUFFICIENT_STOCK status
            Order failedOrder = createOrder(orderRequest, inventoryItem, "INSUFFICIENT_STOCK");
            failedOrder.setRemarks("Insufficient stock. Available: " + availableStock + ", Requested: " + requestedQuantity);
            orderRepository.save(failedOrder);

            // Send insufficient stock email
            emailService.sendInsufficientStockEmail(
                orderRequest.getCustomerEmail(),
                orderRequest.getCustomerName(),
                inventoryItem,
                requestedQuantity,
                availableStock
            );

            return createInsufficientStockResponse(inventoryItem, requestedQuantity, availableStock, failedOrder);
        }

        // Sufficient stock available - place order
        Order successOrder = createOrder(orderRequest, inventoryItem, "PLACED");
        successOrder.setRemarks("Order placed successfully");
        Order savedOrder = orderRepository.save(successOrder);

        // Update inventory - reduce stock
        Integer newStockLevel = availableStock - requestedQuantity;
        inventoryItem.setUnit(newStockLevel);
        inventoryRepository.save(inventoryItem);

        // Send order confirmation email
        emailService.sendOrderConfirmationEmail(
            orderRequest.getCustomerEmail(),
            orderRequest.getCustomerName(),
            savedOrder,
            inventoryItem
        );

        // Check if stock is now low and send alert
        if (newStockLevel <= lowStockThreshold) {
            emailService.sendLowStockAlertHtml(inventoryItem);
        }

        return createSuccessResponse(savedOrder, inventoryItem, newStockLevel);
    }

    private void validateOrderRequest(OrderRequest request) {
        if (request.getProductName() == null || request.getProductName().trim().isEmpty()) {
            throw new RuntimeException("Product name is required");
        }
        if (request.getQuantityOrdered() == null || request.getQuantityOrdered() <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }
        if (request.getCustomerEmail() == null || request.getCustomerEmail().trim().isEmpty()) {
            throw new RuntimeException("Customer email is required");
        }
        if (!request.getCustomerEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("Invalid email format");
        }
        if (request.getCustomerName() == null || request.getCustomerName().trim().isEmpty()) {
            throw new RuntimeException("Customer name is required");
        }
    }

    private Order createOrder(OrderRequest request, InventoryStock inventoryItem, String status) {
        Order order = new Order();
        order.setProductName(inventoryItem.getProductName());
        order.setModelName(inventoryItem.getModelname());
        order.setQuantityOrdered(request.getQuantityOrdered());
        order.setPricePerUnit(inventoryItem.getPricePerQuantity());
        order.setTotalAmount(inventoryItem.getPricePerQuantity() * request.getQuantityOrdered());
        order.setOrderStatus(status);
        order.setCustomerEmail(request.getCustomerEmail());
        order.setCustomerName(request.getCustomerName());
        return order;
    }

    private OrderResponse createSuccessResponse(Order order, InventoryStock inventoryItem, Integer newStockLevel) {
        OrderResponse response = new OrderResponse();
        response.setSuccess(true);
        response.setOrderId(order.getOrderId());
        response.setProductName(order.getProductName());
        response.setModelName(order.getModelName());
        response.setQuantityOrdered(order.getQuantityOrdered());
        response.setAvailableStock(newStockLevel);
        response.setPricePerUnit(order.getPricePerUnit());
        response.setTotalAmount(order.getTotalAmount());
        response.setOrderStatus(order.getOrderStatus());
        response.setOrderDate(order.getOrderDate());
        response.setMessage("Order placed successfully! Remaining stock: " + newStockLevel + " units");
        
        if (newStockLevel <= lowStockThreshold) {
            response.setMessage(response.getMessage() + " ⚠️ Warning: Low stock alert sent!");
        }
        
        return response;
    }

    private OrderResponse createInsufficientStockResponse(InventoryStock inventoryItem, 
                                                          Integer requested, 
                                                          Integer available,
                                                          Order order) {
        OrderResponse response = new OrderResponse();
        response.setSuccess(false);
        response.setOrderId(order.getOrderId());
        response.setProductName(inventoryItem.getProductName());
        response.setModelName(inventoryItem.getModelname());
        response.setQuantityOrdered(requested);
        response.setAvailableStock(available);
        response.setPricePerUnit(inventoryItem.getPricePerQuantity());
        response.setOrderStatus("INSUFFICIENT_STOCK");
        response.setOrderDate(order.getOrderDate());
        response.setMessage(String.format(
            "Insufficient stock! Requested: %d units, Available: %d units. Shortage: %d units",
            requested, available, (requested - available)
        ));
        return response;
    }

    private OrderResponse createErrorResponse(String message, OrderRequest request) {
        OrderResponse response = new OrderResponse();
        response.setSuccess(false);
        response.setMessage(message);
        response.setProductName(request.getProductName());
        response.setModelName(request.getModelName());
        response.setQuantityOrdered(request.getQuantityOrdered());
        response.setOrderStatus("ERROR");
        return response;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }

    public List<Order> getOrdersByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmail(email);
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByOrderStatus(status);
    }
}