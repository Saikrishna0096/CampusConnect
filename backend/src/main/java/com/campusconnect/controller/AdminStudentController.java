
package com.campusconnect.controller;

import com.campusconnect.entity.Student;
import com.campusconnect.repository.StudentRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/admin/students")
public class AdminStudentController {

    private final StudentRepository studentRepository;

    public AdminStudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Get all registered students
    @GetMapping
    public List<Map<String, Object>> getAllStudents() {

        List<Student> students = studentRepository.findAll();

        return students.stream().map(student -> {

            Map<String, Object> studentData = new LinkedHashMap<>();

            studentData.put("id", student.getId());
            studentData.put("name", student.getName());
            studentData.put("registerNumber", student.getRegisterNumber());
            studentData.put("email", student.getEmail());
            studentData.put("department", student.getDepartment());
            studentData.put("degree", student.getDegree());
            studentData.put("yearOfStudy", student.getYearOfStudy());
            studentData.put("skills", student.getSkills());

            return studentData;

        }).toList();
    }
}
