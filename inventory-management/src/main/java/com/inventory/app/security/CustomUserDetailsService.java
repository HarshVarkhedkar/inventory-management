// File: src/main/java/com/inventory/app/security/CustomUserDetailsService.java

package com.inventory.app.security;

import java.util.ArrayList;
import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.inventory.app.model.Staff;
import com.inventory.app.repository.StaffRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private StaffRepository staffRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Staff staff = staffRepository.findByEmail(username);
        
        if (staff == null) {
            staff = staffRepository.findByPhoneNumber(username);
        }
        
        if (staff == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        if (!"ACTIVE".equalsIgnoreCase(staff.getStatus())) {
            throw new UsernameNotFoundException("User account is not active");
        }

        Collection<GrantedAuthority> authorities = new ArrayList<>();
        if (staff.getRights() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + staff.getRights().toUpperCase()));
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_STAFF"));
        }

        return new User(
            staff.getEmail(),
            staff.getPassword(),
            authorities
        );
    }

    public Staff getStaffByEmail(String email) {
        return staffRepository.findByEmail(email);
    }

    public Staff getStaffByPhoneNumber(String phoneNumber) {
        return staffRepository.findByPhoneNumber(phoneNumber);
    }
}