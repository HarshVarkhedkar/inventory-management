package com.inventory.app.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.inventory.app.model.InventoryStock;
import com.inventory.app.model.Order;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${inventory.email.enabled:true}")
    private boolean emailEnabled;

    @Value("${inventory.email.from}")
    private String fromEmail;

    @Value("${inventory.email.to}")
    private String toEmail;

    @Value("${inventory.email.cc:}")
    private String ccEmail;

    /**
     * Send simple text email for low stock alert
     */
    public void sendLowStockAlert(InventoryStock stock) {
        if (!emailEnabled) {
            System.out.println("Email notifications are disabled");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            
            if (ccEmail != null && !ccEmail.trim().isEmpty()) {
                message.setCc(ccEmail);
            }
            
            message.setSubject("⚠️ LOW STOCK ALERT - " + stock.getProductName());
            message.setText(createSimpleEmailBody(stock));
            
            mailSender.send(message);
            System.out.println("Low stock alert email sent for: " + stock.getProductName());
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send HTML formatted email for low stock alert
     */
    public void sendLowStockAlertHtml(InventoryStock stock) {
        if (!emailEnabled) {
            System.out.println("Email notifications are disabled");
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            
            if (ccEmail != null && !ccEmail.trim().isEmpty()) {
                helper.setCc(ccEmail);
            }
            
            helper.setSubject("⚠️ LOW STOCK ALERT - " + stock.getProductName());
            helper.setText(createHtmlEmailBody(stock), true);
            
            mailSender.send(mimeMessage);
            System.out.println("Low stock alert HTML email sent for: " + stock.getProductName());
        } catch (MessagingException e) {
            System.err.println("Failed to send HTML email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create simple text email body
     */
    private String createSimpleEmailBody(InventoryStock stock) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String currentTime = LocalDateTime.now().format(formatter);

        return String.format(
            "LOW STOCK ALERT\n" +
            "=====================================\n\n" +
            "Product Name: %s\n" +
            "Model: %s\n" +
            "Current Stock: %d units\n" +
            "Price per Unit: ₹%.2f\n" +
            "Total Value: ₹%.2f\n" +
            "Status: %s\n\n" +
            "⚠️ WARNING: Stock quantity is critically low!\n" +
            "Please reorder immediately to avoid stockout.\n\n" +
            "Alert Time: %s\n" +
            "Last Updated: %s\n\n" +
            "=====================================\n" +
            "This is an automated notification from Inventory Management System.",
            stock.getProductName(),
            stock.getModelname() != null ? stock.getModelname() : "N/A",
            stock.getUnit(),
            stock.getPricePerQuantity(),
            stock.getTotalPrice(),
            stock.getStatus() != null ? stock.getStatus() : "N/A",
            currentTime,
            stock.getUpdatedDate() != null ? stock.getUpdatedDate().format(formatter) : "N/A"
        );
    }

    /**
     * Create HTML formatted email body
     */
    private String createHtmlEmailBody(InventoryStock stock) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String currentTime = LocalDateTime.now().format(formatter);

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #dc3545; color: white; padding: 20px; text-align: center; border-radius: 5px 5px 0 0; }
                    .content { background-color: #f8f9fa; padding: 20px; border: 1px solid #dee2e6; }
                    .alert-box { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 20px 0; }
                    .info-table { width: 100%%; border-collapse: collapse; margin: 20px 0; }
                    .info-table td { padding: 10px; border-bottom: 1px solid #dee2e6; }
                    .info-table td:first-child { font-weight: bold; width: 40%%; }
                    .footer { background-color: #e9ecef; padding: 15px; text-align: center; font-size: 12px; color: #6c757d; border-radius: 0 0 5px 5px; }
                    .critical { color: #dc3545; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>⚠️ LOW STOCK ALERT</h1>
                    </div>
                    <div class="content">
                        <div class="alert-box">
                            <strong>⚠️ WARNING:</strong> Stock quantity is critically low! Please reorder immediately to avoid stockout.
                        </div>
                        
                        <h2>Product Details</h2>
                        <table class="info-table">
                            <tr>
                                <td>Product Name</td>
                                <td><strong>%s</strong></td>
                            </tr>
                            <tr>
                                <td>Model</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td>Current Stock</td>
                                <td class="critical">%d units</td>
                            </tr>
                            <tr>
                                <td>Price per Unit</td>
                                <td>₹%.2f</td>
                            </tr>
                            <tr>
                                <td>Total Value</td>
                                <td>₹%.2f</td>
                            </tr>
                            <tr>
                                <td>Status</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td>Alert Time</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td>Last Updated</td>
                                <td>%s</td>
                            </tr>
                        </table>
                    </div>
                    <div class="footer">
                        <p>This is an automated notification from Inventory Management System.</p>
                        <p>Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            stock.getProductName(),
            stock.getModelname() != null ? stock.getModelname() : "N/A",
            stock.getUnit(),
            stock.getPricePerQuantity(),
            stock.getTotalPrice(),
            stock.getStatus() != null ? stock.getStatus() : "N/A",
            currentTime,
            stock.getUpdatedDate() != null ? stock.getUpdatedDate().format(formatter) : "N/A"
        );
    }

    /**
     * Test email connectivity
     */
    public boolean testEmailConfiguration() {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Test Email - Inventory Management System");
            message.setText("This is a test email. Email configuration is working correctly!");
            
            mailSender.send(message);
            System.out.println("Test email sent successfully");
            return true;
        } catch (Exception e) {
            System.err.println("Test email failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void sendOrderConfirmationEmail(String customerEmail, String customerName, 
                                          Order order, InventoryStock inventory) {
        if (!emailEnabled) {
            System.out.println("Email notifications are disabled");
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(customerEmail);
            helper.setSubject("✅ Order Confirmation - Order #" + order.getOrderId());
            helper.setText(createOrderConfirmationHtml(customerName, order, inventory), true);
            
            mailSender.send(mimeMessage);
            System.out.println("Order confirmation email sent to: " + customerEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send order confirmation email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send insufficient stock email to customer
     */
    public void sendInsufficientStockEmail(String customerEmail, String customerName,
                                          InventoryStock inventory, Integer requested, 
                                          Integer available) {
        if (!emailEnabled) {
            System.out.println("Email notifications are disabled");
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(customerEmail);
            helper.setSubject("⚠️ Insufficient Stock - " + inventory.getProductName());
            helper.setText(createInsufficientStockHtml(customerName, inventory, requested, available), true);
            
            mailSender.send(mimeMessage);
            System.out.println("Insufficient stock email sent to: " + customerEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send insufficient stock email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create order confirmation HTML email
     */
    private String createOrderConfirmationHtml(String customerName, Order order, InventoryStock inventory) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #28a745; color: white; padding: 20px; text-align: center; border-radius: 5px 5px 0 0; }
                    .content { background-color: #f8f9fa; padding: 20px; border: 1px solid #dee2e6; }
                    .success-box { background-color: #d4edda; border-left: 4px solid #28a745; padding: 15px; margin: 20px 0; }
                    .info-table { width: 100%%; border-collapse: collapse; margin: 20px 0; background-color: white; }
                    .info-table td { padding: 12px; border-bottom: 1px solid #dee2e6; }
                    .info-table td:first-child { font-weight: bold; width: 40%%; background-color: #f8f9fa; }
                    .footer { background-color: #e9ecef; padding: 15px; text-align: center; font-size: 12px; color: #6c757d; border-radius: 0 0 5px 5px; }
                    .highlight { color: #28a745; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>✅ Order Confirmation</h1>
                    </div>
                    <div class="content">
                        <p>Dear <strong>%s</strong>,</p>
                        
                        <div class="success-box">
                            <strong>🎉 Your order has been placed successfully!</strong>
                        </div>
                        
                        <h2>Order Details</h2>
                        <table class="info-table">
                            <tr>
                                <td>Order ID</td>
                                <td><span class="highlight">#%s</span></td>
                            </tr>
                            <tr>
                                <td>Product Name</td>
                                <td><strong>%s</strong></td>
                            </tr>
                            <tr>
                                <td>Model</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td>Quantity Ordered</td>
                                <td><strong>%d units</strong></td>
                            </tr>
                            <tr>
                                <td>Price per Unit</td>
                                <td>₹%.2f</td>
                            </tr>
                            <tr>
                                <td>Total Amount</td>
                                <td class="highlight">₹%.2f</td>
                            </tr>
                            <tr>
                                <td>Order Status</td>
                                <td><span style="color: #28a745; font-weight: bold;">%s</span></td>
                            </tr>
                            <tr>
                                <td>Order Date</td>
                                <td>%s</td>
                            </tr>
                        </table>
                        
                        <p>Thank you for your order! We will process it shortly.</p>
                    </div>
                    <div class="footer">
                        <p>This is an automated email from Inventory Management System.</p>
                        <p>Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            customerName,
            order.getOrderId(),
            order.getProductName(),
            order.getModelName() != null ? order.getModelName() : "N/A",
            order.getQuantityOrdered(),
            order.getPricePerUnit(),
            order.getTotalAmount(),
            order.getOrderStatus(),
            order.getOrderDate() != null ? order.getOrderDate().format(formatter) : "N/A"
        );
    }

    /**
     * Create insufficient stock HTML email
     */
    private String createInsufficientStockHtml(String customerName, InventoryStock inventory,
                                               Integer requested, Integer available) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String currentTime = LocalDateTime.now().format(formatter);
        Integer shortage = requested - available;

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #dc3545; color: white; padding: 20px; text-align: center; border-radius: 5px 5px 0 0; }
                    .content { background-color: #f8f9fa; padding: 20px; border: 1px solid #dee2e6; }
                    .warning-box { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 20px 0; }
                    .info-table { width: 100%%; border-collapse: collapse; margin: 20px 0; background-color: white; }
                    .info-table td { padding: 12px; border-bottom: 1px solid #dee2e6; }
                    .info-table td:first-child { font-weight: bold; width: 40%%; background-color: #f8f9fa; }
                    .footer { background-color: #e9ecef; padding: 15px; text-align: center; font-size: 12px; color: #6c757d; border-radius: 0 0 5px 5px; }
                    .critical { color: #dc3545; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>⚠️ Insufficient Stock</h1>
                    </div>
                    <div class="content">
                        <p>Dear <strong>%s</strong>,</p>
                        
                        <div class="warning-box">
                            <strong>⚠️ We're sorry!</strong> We don't have enough stock to fulfill your order.
                        </div>
                        
                        <h2>Order Details</h2>
                        <table class="info-table">
                            <tr>
                                <td>Product Name</td>
                                <td><strong>%s</strong></td>
                            </tr>
                            <tr>
                                <td>Model</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td>Quantity Requested</td>
                                <td class="critical">%d units</td>
                            </tr>
                            <tr>
                                <td>Available Stock</td>
                                <td><strong>%d units</strong></td>
                            </tr>
                            <tr>
                                <td>Shortage</td>
                                <td class="critical">%d units</td>
                            </tr>
                            <tr>
                                <td>Price per Unit</td>
                                <td>₹%.2f</td>
                            </tr>
                            <tr>
                                <td>Request Time</td>
                                <td>%s</td>
                            </tr>
                        </table>
                        
                        <h3>What can you do?</h3>
                        <ul>
                            <li>Place an order for the available <strong>%d units</strong></li>
                            <li>Wait for restocking (we'll notify you)</li>
                            <li>Contact our support team for more information</li>
                        </ul>
                        
                        <p>We apologize for the inconvenience and appreciate your understanding.</p>
                    </div>
                    <div class="footer">
                        <p>This is an automated email from Inventory Management System.</p>
                        <p>For assistance, please contact our support team.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            customerName,
            inventory.getProductName(),
            inventory.getModelname() != null ? inventory.getModelname() : "N/A",
            requested,
            available,
            shortage,
            inventory.getPricePerQuantity(),
            currentTime,
            available
        );
    }

    public boolean sendCustomEmail(String to, String subject, String body) {
        
    try {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setFrom(fromEmail);

        // HTML Email Template
        String htmlContent = """
            <div style="font-family: Arial, sans-serif; padding: 20px; background-color: #f6f8fa;">
                <div style="max-width: 600px; margin: auto; background: white; padding: 25px; 
                            border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);">

                    <h2 style="color: #0d6efd; text-align: center; margin-bottom: 20px;">
                        📧 Inventory Management Notification
                    </h2>

                    <p style="font-size: 16px; color: #333; line-height: 1.6;">
                        """ + body + """
                    </p>

                    <hr style="margin: 30px 0; border: 0; border-top: 1px solid #eee;">

                    <p style="font-size: 14px; color: #666; text-align: center;">
                        This is an automated email from the Inventory Management System.
                        <br>Do not reply directly to this email.
                    </p>

                    <div style="text-align: center; margin-top: 20px;">
                        <a href="https://your-website.com" 
                           style="background: #0d6efd; color: white; padding: 10px 20px; 
                                  text-decoration: none; border-radius: 5px; font-size: 14px;">
                            Visit Dashboard
                        </a>
                    </div>
                </div>
            </div>
        """;
System.out.println("📧 DEBUG EmailService: sendCustomEmail() called");
System.out.println("➡ to: " + to);
System.out.println("➡ subject: " + subject);
System.out.println("➡ body: " + body);
        helper.setText(htmlContent, true); // true = HTML enabled

        mailSender.send(mimeMessage);
        return true;
        

    } catch (Exception e) {
        System.out.println("❌ Error sending custom HTML email: " + e.getMessage());
        return false;
    }
}

}