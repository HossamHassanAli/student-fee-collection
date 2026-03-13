package com.feecollection.student.service;

import com.feecollection.student.dto.StudentDTO;

import java.util.List;

public interface StudentService {

    StudentDTO createStudent(StudentDTO studentDTO);

    StudentDTO getStudentById(Long id);

    List<StudentDTO> getAllStudents();

    StudentDTO updateStudent(Long id, StudentDTO studentDTO);

    void deleteStudent(Long id);

    List<StudentDTO> getStudentsBySchool(String schoolName);

    List<StudentDTO> getStudentsByGrade(String grade);

    List<StudentDTO> searchStudentsByName(String name);
}
