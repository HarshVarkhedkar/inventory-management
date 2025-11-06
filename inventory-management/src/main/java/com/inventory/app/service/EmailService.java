package com.inventory.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.inventory.app.model.InventoryStock;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
}