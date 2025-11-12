// File: src/main/java/com/inventory/app/controller/AuthController.java

package com.inventory.app.controller;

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
     * 
     * Request Body:
     * {
     *   "username": "admin@example.com",  // or phone number
     *   "password": "password123"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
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
     * Register new staff member (only ADMIN can do this)
     * POST: http://localhost:8080/api/auth/register
     * 
     * Request Body:
     * {
     *   "name": "John Doe",
     *   "email": "john@example.com",
     *   "password": "password123",
     *   "phoneNumber": "9876543210",
     *   "designation": "Manager",
     *   "department": "IT",
     *   "rights": "ADMIN"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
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
                !registerRequest.getPhoneNumber().matches("^[0-9]{10}$")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Phone number must be 10 digits");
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

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("User registered successfully! ID: " + savedStaff.getId());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}