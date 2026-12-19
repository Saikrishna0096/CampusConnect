
package com.campusconnect.service;

import com.campusconnect.entity.Job;
import com.campusconnect.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Add new job
    public Job addJob(Job job) {
        return jobRepository.save(job);
    }

    // Get all active jobs
    public List<Job> getAllActiveJobs() {
        return jobRepository.findByActiveTrue();
    }

    // Get job by ID
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElse(null);
    }

    // Update existing job
    public Job updateJob(Long id, Job updatedJob) {

        Job existingJob = jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        existingJob.setCompanyName(updatedJob.getCompanyName());
        existingJob.setJobTitle(updatedJob.getJobTitle());
        existingJob.setDescription(updatedJob.getDescription());
        existingJob.setLocation(updatedJob.getLocation());
        existingJob.setJobType(updatedJob.getJobType());
        existingJob.setSalary(updatedJob.getSalary());
        existingJob.setEligibility(updatedJob.getEligibility());
        existingJob.setDeadline(updatedJob.getDeadline());
        existingJob.setActive(updatedJob.isActive());

        return jobRepository.save(existingJob);
    }

    // Deactivate job
    public Job deactivateJob(Long id) {

        Job existingJob = jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        existingJob.setActive(false);

        return jobRepository.save(existingJob);
    }

}
