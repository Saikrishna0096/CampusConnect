
package com.campusconnect.service;

import com.campusconnect.entity.Admin;
import com.campusconnect.repository.AdminRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public Admin createAdmin(String name, String email, String password) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new RuntimeException("All fields are required!");
        }

        email = email.trim().toLowerCase();

        if (adminRepository.existsByEmail(email)) {
            throw new RuntimeException("Admin email already exists!");
        }

        Admin admin = new Admin();
        admin.setName(name.trim());
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));

        return adminRepository.save(admin);
    }

    public Admin loginAdmin(String email, String password) {

        if (email == null || password == null) {
            throw new RuntimeException("Email and password are required!");
        }

        Admin admin = adminRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password!"));

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("Invalid email or password!");
        }

        return admin;
    }

    public void resetAdminPassword(String email, String newPassword) {

        if (newPassword == null || newPassword.isBlank()) {
            throw new RuntimeException("Password is required!");
        }

        Admin admin = adminRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new RuntimeException("Admin account not found!"));

        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
    }
}
