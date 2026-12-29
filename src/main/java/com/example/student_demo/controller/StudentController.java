package com.example.student_demo.controller;

import com.example.student_demo.entity.Student;
import com.example.student_demo.exception.StudentNotFoundException;
import com.example.student_demo.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "Manage student records and search students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "Add a student", description = "Creates a student and returns the saved record.")
    @ApiResponse(responseCode = "201", description = "Student created",
            content = @Content(schema = @Schema(implementation = Student.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student addStudent(@RequestBody Student student) {
        return studentService.saveStudent(student);
    }

    @Operation(summary = "Retrieve all students")
    @ApiResponse(responseCode = "200", description = "Students retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.findAllStudents();
    }

    @Operation(summary = "Retrieve a student by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student retrieved",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = String.class)))
    })
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable int id) {
        return studentService.findStudentById(id);
    }

    @Operation(summary = "Update a student by ID", description = "Replaces the student's name, email, and age.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = String.class)))
    })
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable int id, @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }

    @Operation(summary = "Find a student by name")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/name/{name}")
    public Student getStudentByName(@PathVariable String name) {
        return studentService.findStudentByName(name)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with name: " + name));
    }

    @Operation(summary = "Find students by maximum age")
    @ApiResponse(responseCode = "200", description = "Matching students retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    @GetMapping("/age/{age}")
    public List<Student> getStudentsByMaximumAge(@PathVariable int age) {
        return studentService.findStudentsByAge(age);
    }

    @Operation(summary = "Find students enrolled in a course")
    @ApiResponse(responseCode = "200", description = "Matching students retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    @GetMapping("/course/{courseId}")
    public List<Student> getStudentsByCourse(@PathVariable int courseId) {
        return studentService.findStudentsByCourseId(courseId);
    }

}
