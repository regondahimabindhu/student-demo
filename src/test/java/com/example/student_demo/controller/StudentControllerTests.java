package com.example.student_demo.controller;

import com.example.student_demo.entity.Student;
import com.example.student_demo.entity.Course;
import com.example.student_demo.exception.CourseNotFoundException;
import com.example.student_demo.service.CourseService;
import com.example.student_demo.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:student_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
@AutoConfigureMockMvc
class StudentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private CourseService courseService;

    @Test
    void servesSwaggerUiAndDocumentsAllStudentEndpoints() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/students'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/students'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].put.requestBody").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].put.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].put.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/students/name/{name}'].get").exists())
                .andExpect(jsonPath("$.paths['/students/age/{age}'].get").exists())
                .andExpect(jsonPath("$.paths['/students/course/{courseId}'].get").exists())
                .andExpect(jsonPath("$.paths['/courses'].post").exists())
                .andExpect(jsonPath("$.paths['/courses'].get").exists())
                .andExpect(jsonPath("$.paths['/courses/{id}'].get.responses['404']").exists());
    }

    @Test
    void createsStudent() throws Exception {
        when(studentService.saveStudent(any(Student.class)))
                .thenReturn(new Student(1, "Bindhu", "bindhu@example.com", 21));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Bindhu","email":"bindhu@example.com","age":21}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bindhu"));
    }

    @Test
    void retrievesAllStudents() throws Exception {
        when(studentService.findAllStudents())
                .thenReturn(List.of(new Student(1, "Bindhu", "bindhu@example.com", 21)));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void retrievesStudentById() throws Exception {
        when(studentService.findStudentById(1))
                .thenReturn(new Student(1, "Bindhu", "bindhu@example.com", 21));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findsStudentByName() throws Exception {
        when(studentService.findStudentByName("Bindhu"))
                .thenReturn(java.util.Optional.of(new Student(1, "Bindhu", "bindhu@example.com", 21)));

        mockMvc.perform(get("/students/name/Bindhu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bindhu"));
    }

    @Test
    void findsStudentsByMaximumAge() throws Exception {
        when(studentService.findStudentsByAge(21))
                .thenReturn(List.of(new Student(1, "Bindhu", "bindhu@example.com", 21)));

        mockMvc.perform(get("/students/age/21"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].age").value(21));
    }

    @Test
    void findsStudentsByCourse() throws Exception {
        when(studentService.findStudentsByCourseId(5))
                .thenReturn(List.of(new Student(1, "Bindhu", "bindhu@example.com", 21)));

        mockMvc.perform(get("/students/course/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void updatesStudentById() throws Exception {
        when(studentService.updateStudent(org.mockito.ArgumentMatchers.eq(1), any(Student.class)))
                .thenReturn(new Student(1, "Updated", "updated@example.com", 22));

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Updated","email":"updated@example.com","age":22}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void createsCourse() throws Exception {
        when(courseService.saveCourse(any(Course.class)))
                .thenReturn(new Course(1, "Computer Science", 4));

        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseName":"Computer Science","duration":4}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.courseName").value("Computer Science"));
    }

    @Test
    void rejectsInvalidCourse() throws Exception {
        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseName":" ","duration":12}
                                """))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).saveCourse(any(Course.class));
    }

    @Test
    void returnsStructuredValidationError() throws Exception {
        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseName":" ","duration":12}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("Course name must not be blank"),
                                org.hamcrest.Matchers.containsString("Course duration must not exceed 11"))))
                .andExpect(jsonPath("$.path").value("/courses"));
    }

    @Test
    void returnsStructuredErrorWhenRequestBodyIsMissing() throws Exception {
        mockMvc.perform(post("/courses").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid Request Body"))
                .andExpect(jsonPath("$.message").value(
                        "Request body is missing or contains invalid JSON"))
                .andExpect(jsonPath("$.path").value("/courses"));
    }

    @Test
    void returnsStructuredErrorForInvalidPathParameter() throws Exception {
        mockMvc.perform(get("/students/age/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid Request Parameter"))
                .andExpect(jsonPath("$.message").value(
                        "Request parameter 'age' has an invalid value"))
                .andExpect(jsonPath("$.path").value("/students/age/not-a-number"));
    }

    @Test
    void returnsStructuredNotFoundForMissingStudent() throws Exception {
        when(studentService.findStudentById(100))
                .thenThrow(new com.example.student_demo.exception.StudentNotFoundException(
                        "Student not found with id: 100"));

        mockMvc.perform(get("/students/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Resource Not Found"))
                .andExpect(jsonPath("$.message").value("Student not found with id: 100"))
                .andExpect(jsonPath("$.path").value("/students/100"));
    }

    @Test
    void returnsSanitizedInternalServerError() throws Exception {
        when(courseService.findCourseById(500))
                .thenThrow(new IllegalStateException("sensitive internal detail"));

        mockMvc.perform(get("/courses/500"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString("sensitive"))))
                .andExpect(jsonPath("$.path").value("/courses/500"));
    }

    @Test
    void handlesMissingRequestParameter() {
        var handler = new com.example.student_demo.exception.GlobalExceptionHandler();
        var request = new MockHttpServletRequest("GET", "/students");

        var response = handler.handleInvalidRequestParameters(
                new MissingServletRequestParameterException("name", "String"), request);

        org.junit.jupiter.api.Assertions.assertEquals(400, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals(
                "Required request parameter 'name' is missing",
                response.getBody().message());
        org.junit.jupiter.api.Assertions.assertEquals("/students", response.getBody().path());
    }

    @Test
    void retrievesAllCourses() throws Exception {
        when(courseService.findAllCourses())
                .thenReturn(List.of(new Course(1, "Computer Science", 4)));

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseName").value("Computer Science"));
    }

    @Test
    void retrievesCourseById() throws Exception {
        when(courseService.findCourseById(1))
                .thenReturn(new Course(1, "Computer Science", 4));

        mockMvc.perform(get("/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void returnsNotFoundForMissingCourse() throws Exception {
        when(courseService.findCourseById(100))
                .thenThrow(new com.example.student_demo.exception.CourseNotFoundException(
                        "Course not found with id: 100"));

        mockMvc.perform(get("/courses/100"))
                .andExpect(status().isNotFound());
    }
}
