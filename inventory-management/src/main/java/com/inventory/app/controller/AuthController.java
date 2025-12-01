// File: src/main/java/com/inventory/app/controller/AuthController.java

package com.inventory.app.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.app.dto.LoginRequest;
import com.inventory.app.dto.LoginResponse;
import com.inventory.app.dto.RegisterRequest;
import com.inventory.app.model.Staff;
import com.inventory.app.repository.StaffRepository;
import com.inventory.app.security.CustomUserDetailsService;
import com.inventory.app.security.JwtUtil;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Login endpoint - accepts email or phone number
     * POST: http://localhost:8080/api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Validate input
            if (loginRequest.getUsername() == null || loginRequest.getUsername().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Username/Email is required");
            }
            if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Password is required");
            }

            // Authenticate user
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );

            // Load user details
            final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
            
            // Get staff info
            Staff staff = userDetailsService.getStaffByEmail(loginRequest.getUsername());
            if (staff == null) {
                staff = userDetailsService.getStaffByPhoneNumber(loginRequest.getUsername());
            }

            if (staff == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Staff member not found");
            }

            // Extract role
            String role = staff.getRights() != null ? staff.getRights() : "STAFF";

            // Generate JWT token
            final String jwt = jwtUtil.generateToken(userDetails, role);

            // Create response
            LoginResponse response = new LoginResponse(
                jwt,
                staff.getEmail(),
                staff.getName(),
                role,
                staff.getId(),
                "Login successful!"
            );

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Register new staff member
     * POST: http://localhost:8080/api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            // Validate input
            if (registerRequest.getName() == null || registerRequest.getName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Name is required");
            }

            if (registerRequest.getEmail() == null || registerRequest.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Email is required");
            }

            if (registerRequest.getPassword() == null || registerRequest.getPassword().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Password is required");
            }

            // Check if email already exists
            if (staffRepository.existsByEmail(registerRequest.getEmail())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Email already exists");
            }

            // Validate email format
            if (!registerRequest.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid email format");
            }

            // Validate phone number if provided
            if (registerRequest.getPhoneNumber() != null && 
                !registerRequest.getPhoneNumber().trim().isEmpty() &&
                !registerRequest.getPhoneNumber().matches("^[0-9]{10}$")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Phone number must be 10 digits");
            }

            // Validate password length
            if (registerRequest.getPassword().length() < 6) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Password must be at least 6 characters long");
            }

            // Create new staff
            Staff newStaff = new Staff();
            newStaff.setName(registerRequest.getName());
            newStaff.setEmail(registerRequest.getEmail());
            newStaff.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
            newStaff.setPhoneNumber(registerRequest.getPhoneNumber());
            newStaff.setDesignation(registerRequest.getDesignation());
            newStaff.setDepartment(registerRequest.getDepartment());
            newStaff.setRights(registerRequest.getRights() != null ? registerRequest.getRights() : "STAFF");
            newStaff.setStatus("ACTIVE");

            Staff savedStaff = staffRepository.save(newStaff);

            // Create success response with user details
            Map<String, Object> responseData = new java.util.HashMap<>();
            responseData.put("success", true);
            responseData.put("message", "User registered successfully!");
            responseData.put("userId", savedStaff.getId());
            responseData.put("email", savedStaff.getEmail());
            responseData.put("name", savedStaff.getName());
            responseData.put("role", savedStaff.getRights());

            return ResponseEntity.status(HttpStatus.CREATED).body(responseData);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Registration failed: " + e.getMessage());
        }
    }
}