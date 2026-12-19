
package com.campusconnect.controller;

import com.campusconnect.entity.Admin;
import com.campusconnect.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginAdmin(
            @RequestBody AdminLoginRequest request,
            HttpSession session) {

        try {

            Admin admin = adminService.loginAdmin(
                    request.getEmail(),
                    request.getPassword()
            );

            // Create admin session
            session.setAttribute("adminId", admin.getId());
            session.setAttribute("adminEmail", admin.getEmail());
            session.setAttribute("adminName", admin.getName());
            session.setAttribute("userRole", "ADMIN");

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("message", "Admin login successful!");
            response.put("id", admin.getId());
            response.put("name", admin.getName());
            response.put("email", admin.getEmail());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutAdmin(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Admin logged out successfully!")
        );
    }

    public static class AdminLoginRequest {

        private String email;
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
