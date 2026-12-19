
package com.campusconnect.service;

import com.campusconnect.entity.Job;
import com.campusconnect.entity.JobApplication;
import com.campusconnect.entity.Student;

import com.campusconnect.repository.JobRepository;
import com.campusconnect.repository.JobApplicationRepository;
import com.campusconnect.repository.StudentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    public JobApplicationService(
            JobApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            JobRepository jobRepository) {

        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
    }

    // Apply for a job
    public JobApplication applyForJob(Long studentId, Long jobId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found!"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found!"));

        if (!job.isActive()) {
            throw new RuntimeException("This job is no longer available!");
        }

        boolean alreadyApplied =
                applicationRepository
                        .existsByStudentIdAndJobId(studentId, jobId);

        if (alreadyApplied) {
            throw new RuntimeException(
                    "You have already applied for this job!");
        }

        JobApplication application = new JobApplication();

        application.setStudent(student);
        application.setJob(job);

        return applicationRepository.save(application);
    }

    // Get applications of a student
    public List<JobApplication> getStudentApplications(Long studentId) {

        return applicationRepository.findByStudentId(studentId);
    }

    // Get all student applications for admin
    public List<JobApplication> getAllApplications() {

        return applicationRepository.findAll();
    }

    // Update application status
    public JobApplication updateApplicationStatus(
            Long applicationId, String status) {

        JobApplication application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Application not found"));

        if (status == null ||
                !List.of("Pending", "Shortlisted", "Rejected", "Selected")
                        .contains(status)) {

            throw new RuntimeException("Invalid application status");
        }

        application.setStatus(status);

        return applicationRepository.save(application);
    }
}
