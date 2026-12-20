
package com.campusconnect.config;

import com.campusconnect.repository.AdminRepository;
import com.campusconnect.service.AdminService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminDataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final AdminService adminService;

    @Value("${CAMPUSCONNECT_ADMIN_PASSWORD:}")
    private String adminPassword;

    public AdminDataInitializer(
            AdminRepository adminRepository,
            AdminService adminService) {
        this.adminRepository = adminRepository;
        this.adminService = adminService;
    }

    @Override
    public void run(String... args) {

        String email = "sr1271@srmist.edu.in";

        if (adminPassword == null || adminPassword.isBlank()) {
            System.out.println("Admin password not configured.");
            return;
        }

        if (adminRepository.existsByEmail(email)) {
            adminService.resetAdminPassword(email, adminPassword);
            System.out.println("Admin password updated successfully.");
            return;
        }

        adminService.createAdmin(
                "CampusConnect Admin",
                email,
                adminPassword
        );

        System.out.println("Initial admin account created.");
    }
}
