
package com.campusconnect.controller;

import com.campusconnect.entity.Job;
import com.campusconnect.service.JobService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Add new job
    @PostMapping
    public Job addJob(@RequestBody Job job) {
        return jobService.addJob(job);
    }

    // Get all active jobs
    @GetMapping
    public List<Job> getAllJobs() {
        return jobService.getAllActiveJobs();
    }

    // Get job by ID
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        Job job = jobService.getJobById(id);

        if (job == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(job);
    }

    // Update existing job
    @PutMapping("/{id}")
    public ResponseEntity<Job> updateJob(
            @PathVariable Long id,
            @RequestBody Job updatedJob) {

        try {
            Job job = jobService.updateJob(id, updatedJob);
            return ResponseEntity.ok(job);

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Deactivate job
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Job> deactivateJob(@PathVariable Long id) {

        try {
            Job job = jobService.deactivateJob(id);
            return ResponseEntity.ok(job);

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
