// File path: src/main/java/com/inventory/app/dto/OrderRequest.java

package com.inventory.app.dto;

public class OrderRequest {
    
    private String productName;
    private String modelName;
    private Integer quantityOrdered;
    private String customerEmail;
    private String customerName;

    // Constructors
    public OrderRequest() {
    }

    public OrderRequest(String productName, String modelName, Integer quantityOrdered, 
                       String customerEmail, String customerName) {
        this.productName = productName;
        this.modelName = modelName;
        this.quantityOrdered = quantityOrdered;
        this.customerEmail = customerEmail;
        this.customerName = customerName;
    }

    // Getters and Setters
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Integer getQuantityOrdered() {
        return quantityOrdered;
    }

    public void setQuantityOrdered(Integer quantityOrdered) {
        this.quantityOrdered = quantityOrdered;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}