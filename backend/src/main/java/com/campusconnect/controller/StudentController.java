
package com.campusconnect.controller;

import com.campusconnect.entity.Student;
import com.campusconnect.service.StudentService;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Student Registration
    @PostMapping("/register")
    public String registerStudent(@RequestBody Student student) {
        return studentService.registerStudent(student);
    }

    // Student Login with server-side session
    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(
            @RequestBody LoginRequest request,
            HttpSession session) {

        String result = studentService.loginStudent(
                request.getEmail(),
                request.getPassword()
        );

        if (!"Login successful!".equals(result)) {
            return ResponseEntity.status(401).body(result);
        }

        Student student =
                studentService.getStudentProfile(request.getEmail());

        if (student == null) {
            return ResponseEntity.status(401)
                    .body("Student account not found!");
        }

        session.setAttribute("studentEmail", student.getEmail());
        session.setAttribute("userRole", "STUDENT");

        return ResponseEntity.ok("Login successful!");
    }

    // Student Profile
    @GetMapping("/profile")
    public ResponseEntity<?> getStudentProfile(
            @RequestParam String email,
            HttpSession session) {

        if (!isAuthorizedStudent(email, session)) {
            return ResponseEntity.status(403)
                    .body("Unauthorized access!");
        }

        Student student = studentService.getStudentProfile(email);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(createProfileResponse(student));
    }

    // Update Student Profile
    @PutMapping("/profile")
    public ResponseEntity<?> updateStudentProfile(
            @RequestParam String email,
            @RequestBody Student updatedDetails,
            HttpSession session) {

        if (!isAuthorizedStudent(email, session)) {
            return ResponseEntity.status(403)
                    .body("Unauthorized access!");
        }

        Student student = studentService.updateStudentProfile(
                email,
                updatedDetails
        );

        if (student == null) {
            return ResponseEntity.badRequest()
                    .body("Unable to update student profile!");
        }

        return ResponseEntity.ok(createProfileResponse(student));
    }

    // Student authorization check
    private boolean isAuthorizedStudent(
            String email, HttpSession session) {

        String loggedInEmail =
                (String) session.getAttribute("studentEmail");

        String role =
                (String) session.getAttribute("userRole");

        return loggedInEmail != null
                && email != null
                && loggedInEmail.equalsIgnoreCase(email)
                && "STUDENT".equals(role);
    }

    // Profile response without password
    private Map<String, Object> createProfileResponse(Student student) {

        Map<String, Object> profile = new LinkedHashMap<>();

        profile.put("name", student.getName());
        profile.put("registerNumber", student.getRegisterNumber());
        profile.put("email", student.getEmail());
        profile.put("department", student.getDepartment());
        profile.put("degree", student.getDegree());
        profile.put("yearOfStudy", student.getYearOfStudy());
        profile.put("skills", student.getSkills());

        return profile;
    }

    // Login request
    public static class LoginRequest {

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
