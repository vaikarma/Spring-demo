package com.example.springdemo.controller;

import com.example.springdemo.entity.Student;
import com.example.springdemo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/students")
public class StudentRestController {
    private final StudentService service;

    @Autowired
    public StudentRestController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = service.findAll();
        if (students.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student>getStudentById(@PathVariable Long id) {
        Optional<Student> student = service.findById(id);
        return student.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student savedStudent = service.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student studentDetails) {
        return service.findById(id)
                .map(existingStudent -> {
                    if (studentDetails.getFirstName() != null) existingStudent.setFirstName(studentDetails.getFirstName());
                    if (studentDetails.getLastName() != null) existingStudent.setLastName(studentDetails.getLastName());
                    if (studentDetails.getAge() != 0) existingStudent.setAge(studentDetails.getAge());
                    if (studentDetails.getEmail() != null) existingStudent.setEmail(studentDetails.getEmail());
                    if (studentDetails.getPhoneNumber() != 0) existingStudent.setPhoneNumber(studentDetails.getPhoneNumber());
                    if (studentDetails.getBirthDate() != null) existingStudent.setBirthDate(studentDetails.getBirthDate());
                    if (studentDetails.getAdmissionDate() != null) existingStudent.setAdmissionDate(studentDetails.getAdmissionDate());

                    Student updatedStudent = service.save(existingStudent);
                    return ResponseEntity.ok(updatedStudent);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
        }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Long id) {
        Optional<Student> student = service.findById(id);

        Map<String, Object> response = new HashMap<>();

        if (student.isPresent()) {
            service.deleteBYId(id);
            response.put("success", true);
            response.put("message", "Student deleted with id: " + id);

            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Student not found with id: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
