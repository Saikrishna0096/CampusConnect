
package com.campusconnect.service;

import com.campusconnect.repository.StudentRepository;
import com.campusconnect.repository.JobRepository;
import com.campusconnect.repository.JobApplicationRepository;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminDashboardService {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    public AdminDashboardService(
            StudentRepository studentRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository) {

        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    public Map<String, Long> getDashboardStats() {

        Map<String, Long> stats = new HashMap<>();

        // Total registered students
        stats.put("totalStudents",
                studentRepository.count());

        // Total active jobs
        stats.put("totalJobs",
                (long) jobRepository.findByActiveTrue().size());

        // Total job applications
        stats.put("totalApplications",
                applicationRepository.count());

        // Applications waiting for review
        stats.put("pendingApplications",
                applicationRepository.countByStatusIgnoreCase("Pending"));

        return stats;
    }
}
