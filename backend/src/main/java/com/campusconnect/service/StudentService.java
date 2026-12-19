
package com.campusconnect.service;

import com.campusconnect.entity.Student;
import com.campusconnect.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Student Registration
    public String registerStudent(Student student) {

        if (student == null) {
            return "Invalid student details!";
        }

        if (student.getName() == null || student.getName().isBlank()
                || student.getEmail() == null || student.getEmail().isBlank()
                || student.getRegisterNumber() == null || student.getRegisterNumber().isBlank()
                || student.getPassword() == null || student.getPassword().isBlank()) {
            return "Please fill all required fields!";
        }

        student.setEmail(student.getEmail().trim().toLowerCase());
        student.setRegisterNumber(student.getRegisterNumber().trim());

        if (studentRepository.existsByEmail(student.getEmail())) {
            return "Email already registered!";
        }

        if (studentRepository.existsByRegisterNumber(student.getRegisterNumber())) {
            return "Register number already registered!";
        }

        String hashedPassword =
                passwordEncoder.encode(student.getPassword());

        student.setPassword(hashedPassword);

        studentRepository.save(student);

        return "Student registered successfully!";
    }

    // Student Login
    public String loginStudent(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return "Email and password are required!";
        }

        email = email.trim().toLowerCase();

        Student student = studentRepository.findByEmail(email)
                .orElse(null);

        if (student == null) {
            return "Email not registered!";
        }

        if (!passwordEncoder.matches(password, student.getPassword())) {
            return "Incorrect password!";
        }

        return "Login successful!";
    }

    // Get Student Profile
    public Student getStudentProfile(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        return studentRepository.findByEmail(email.trim().toLowerCase())
                .orElse(null);
    }

    // Update Student Profile
    public Student updateStudentProfile(String email, Student updatedDetails) {

        if (email == null || email.isBlank() || updatedDetails == null) {
            return null;
        }

        Student student = studentRepository
                .findByEmail(email.trim().toLowerCase())
                .orElse(null);

        if (student == null) {
            return null;
        }

        if (updatedDetails.getName() == null
                || updatedDetails.getName().isBlank()) {
            return null;
        }

        // Update only editable profile fields
        student.setName(updatedDetails.getName().trim());
        student.setDepartment(updatedDetails.getDepartment());
        student.setDegree(updatedDetails.getDegree());
        student.setYearOfStudy(updatedDetails.getYearOfStudy());
        student.setSkills(updatedDetails.getSkills());

        return studentRepository.save(student);
    }
}
