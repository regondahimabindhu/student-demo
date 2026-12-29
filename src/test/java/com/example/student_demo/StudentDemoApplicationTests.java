package com.example.student_demo;

import org.junit.jupiter.api.Test;
import com.example.student_demo.entity.Student;
import com.example.student_demo.exception.StudentNotFoundException;
import com.example.student_demo.repository.StudentRepository;
import com.example.student_demo.service.StudentService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StudentDemoApplicationTests {

	private final StudentRepository studentRepository = mock(StudentRepository.class);
	private final StudentService studentService = new StudentService(studentRepository);

	@Test
	void savesStudent() {
		Student student = new Student(null, "Bindhu", "bindhu@gmail.com", 21);
		when(studentRepository.save(student)).thenReturn(student);

		assertSame(student, studentService.saveStudent(student));
	}

	@Test
	void findsAllStudents() {
		List<Student> students = List.of(new Student(1, "Bindhu", "bindhu@gmail.com", 21));
		when(studentRepository.findAll()).thenReturn(students);

		assertEquals(students, studentService.findAllStudents());
	}

	@Test
	void findsStudentById() {
		Student student = new Student(1, "Bindhu", "bindhu@gmail.com", 21);
		when(studentRepository.findById(1)).thenReturn(Optional.of(student));

		assertSame(student, studentService.findStudentById(1));
	}

	@Test
	void updatesStudentById() {
		Student student = new Student(1, "Old Name", "old@example.com", 20);
		Student details = new Student(null, "New Name", "new@example.com", 22);
		when(studentRepository.findById(1)).thenReturn(Optional.of(student));
		when(studentRepository.save(student)).thenReturn(student);

		Student updatedStudent = studentService.updateStudent(1, details);

		assertSame(student, updatedStudent);
		assertEquals(1, updatedStudent.getId());
		assertEquals("New Name", updatedStudent.getName());
		assertEquals("new@example.com", updatedStudent.getEmail());
		assertEquals(22, updatedStudent.getAge());
	}

	@Test
	void throwsWhenStudentDoesNotExist() {
		when(studentRepository.findById(100)).thenReturn(Optional.empty());

		assertThrows(StudentNotFoundException.class, () -> studentService.findStudentById(100));
	}

	@Test
	void doesNotSaveWhenUpdatingMissingStudent() {
		when(studentRepository.findById(100)).thenReturn(Optional.empty());

		assertThrows(StudentNotFoundException.class,
				() -> studentService.updateStudent(100, new Student(null, "Missing", "missing@example.com", 20)));
	}
}
