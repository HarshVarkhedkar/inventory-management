package com.inventory.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.dto.SendEmailRequest;
import com.inventory.app.service.EmailService;

@RestController
@RequestMapping("/api/admin")
public class AdminEmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send-email")
    public ResponseEntity<String> sendCustomEmail(@RequestBody SendEmailRequest request) {
        
        // Enhanced debugging
        System.out.println("🔥 CONTROLLER DEBUG: Full request object => " + request);
        System.out.println("🔥 CONTROLLER DEBUG: request.getTo() => " + request.getTo());
        System.out.println("🔥 CONTROLLER DEBUG: request.getSubject() => " + request.getSubject());
        System.out.println("🔥 CONTROLLER DEBUG: request.getMessage() => " + request.getMessage());

        // Validate 'to' field
        if (request.getTo() == null || request.getTo().trim().isEmpty()) {
            System.err.println("❌ ERROR: 'to' field is null or empty");
            return ResponseEntity.badRequest()
                .body("❌ ERROR: 'to' email cannot be null or empty");
        }

        // Validate email format
        if (!request.getTo().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return ResponseEntity.badRequest()
                .body("❌ ERROR: Invalid email format");
        }

        // Send email
        boolean sent = emailService.sendCustomEmail(
                request.getTo(),
                request.getSubject(),
                request.getMessage()
        );

        return sent 
            ? ResponseEntity.ok("✅ Email sent successfully!")
            : ResponseEntity.status(500).body("❌ Failed to send email.");
    }
}