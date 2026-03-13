package com.feecollection.student.repository;

import com.feecollection.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findBySchoolName(String schoolName);

    List<Student> findByGrade(String grade);

    List<Student> findByStudentNameContainingIgnoreCase(String name);

    boolean existsByMobileNumber(String mobileNumber);
}
