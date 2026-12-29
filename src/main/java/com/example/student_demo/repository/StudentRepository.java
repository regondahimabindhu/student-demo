package com.example.student_demo.repository;

import com.example.student_demo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    Optional<Student> findByName(String name);

    List<Student> findByAgeLessThanEqual(int age);

    List<Student> findByCourse_Id(Integer courseId);
}
