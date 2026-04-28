package com.examplanner.repository;

import com.examplanner.entity.Student;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserUsername(String username);

    boolean existsByStudentCode(String studentCode);
}
