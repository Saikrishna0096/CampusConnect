
package com.campusconnect.controller;

import com.campusconnect.entity.JobApplication;
import com.campusconnect.service.JobApplicationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/applications")
public class AdminApplicationController {

    private final JobApplicationService applicationService;

    public AdminApplicationController(
            JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Get all applications
    @GetMapping
    public List<JobApplication> getAllApplications() {
        return applicationService.getAllApplications();
    }

    // Update application status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        try {
            JobApplication updated =
                    applicationService.updateApplicationStatus(
                            id, request.get("status"));

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
