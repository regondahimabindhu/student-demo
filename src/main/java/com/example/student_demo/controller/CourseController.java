package com.example.student_demo.controller;

import com.example.student_demo.entity.Course;
import com.example.student_demo.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/courses")
@Tag(name = "Courses", description = "Manage courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @Operation(summary = "Create a course")
    @ApiResponse(responseCode = "201", description = "Course created")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course addCourse(@Valid @RequestBody Course course) {
        return courseService.saveCourse(course);
    }

    @Operation(summary = "Retrieve all courses")
    @ApiResponse(responseCode = "200", description = "Courses retrieved")
    @GetMapping
    public List<Course> getAllCourses() {
        return courseService.findAllCourses();
    }

    @Operation(summary = "Retrieve a course by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course retrieved"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable int id) {
        return courseService.findCourseById(id);
    }

}
