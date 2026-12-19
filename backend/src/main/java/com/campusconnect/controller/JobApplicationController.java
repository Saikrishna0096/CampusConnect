
package com.campusconnect.controller;

import com.campusconnect.entity.JobApplication;
import com.campusconnect.entity.Student;
import com.campusconnect.repository.StudentRepository;
import com.campusconnect.service.JobApplicationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;
    private final StudentRepository studentRepository;

    public JobApplicationController(
            JobApplicationService applicationService,
            StudentRepository studentRepository) {

        this.applicationService = applicationService;
        this.studentRepository = studentRepository;
    }

    // Submit a job application
    @PostMapping
    public ResponseEntity<?> applyForJob(
            @RequestParam String email,
            @RequestParam Long jobId) {

        Student student = studentRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElse(null);

        if (student == null) {
            return ResponseEntity.badRequest()
                    .body("Student not found!");
        }

        try {
            JobApplication application =
                    applicationService.applyForJob(
                            student.getId(), jobId
                    );

            return ResponseEntity.ok(
                    createApplicationResponse(application)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all applications of a student
    @GetMapping
    public ResponseEntity<?> getStudentApplications(
            @RequestParam String email) {

        Student student = studentRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElse(null);

        if (student == null) {
            return ResponseEntity.badRequest()
                    .body("Student not found!");
        }

        List<JobApplication> applications =
                applicationService.getStudentApplications(
                        student.getId()
                );

        return ResponseEntity.ok(
                applications.stream()
                        .map(this::createApplicationResponse)
                        .toList()
        );
    }

    // Return safe application details without exposing passwords
    private Map<String, Object> createApplicationResponse(
            JobApplication application) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", application.getId());
        response.put("jobId", application.getJob().getId());
        response.put("company", application.getJob().getCompanyName());
        response.put("role", application.getJob().getJobTitle());
        response.put("status", application.getStatus());
        response.put("appliedDate", application.getAppliedDate());

        return response;
    }
}