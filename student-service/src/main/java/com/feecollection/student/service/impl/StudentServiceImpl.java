package com.feecollection.student.service.impl;

import com.feecollection.student.dto.StudentDTO;
import com.feecollection.student.entity.Student;
import com.feecollection.student.exception.ResourceNotFoundException;
import com.feecollection.student.exception.DuplicateResourceException;
import com.feecollection.student.repository.StudentRepository;
import com.feecollection.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    public StudentDTO createStudent(StudentDTO studentDTO) {
        log.info("Creating new student: {}", studentDTO.getStudentName());
        
        if (studentRepository.existsByMobileNumber(studentDTO.getMobileNumber())) {
            throw new DuplicateResourceException("Student with mobile number " + studentDTO.getMobileNumber() + " already exists");
        }

        Student student = mapToEntity(studentDTO);
        Student savedStudent = studentRepository.save(student);
        log.info("Student created with ID: {}", savedStudent.getId());
        return mapToDTO(savedStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getStudentById(Long id) {
        log.info("Fetching student with ID: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return mapToDTO(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> getAllStudents() {
        log.info("Fetching all students");
        return studentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public StudentDTO updateStudent(Long id, StudentDTO studentDTO) {
        log.info("Updating student with ID: {}", id);
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        existingStudent.setStudentName(studentDTO.getStudentName());
        existingStudent.setGrade(studentDTO.getGrade());
        existingStudent.setMobileNumber(studentDTO.getMobileNumber());
        existingStudent.setSchoolName(studentDTO.getSchoolName());

        Student updatedStudent = studentRepository.save(existingStudent);
        log.info("Student updated successfully: {}", id);
        return mapToDTO(updatedStudent);
    }

    @Override
    public void deleteStudent(Long id) {
        log.info("Deleting student with ID: {}", id);
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with ID: " + id);
        }
        studentRepository.deleteById(id);
        log.info("Student deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsBySchool(String schoolName) {
        log.info("Fetching students by school: {}", schoolName);
        return studentRepository.findBySchoolName(schoolName).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByGrade(String grade) {
        log.info("Fetching students by grade: {}", grade);
        return studentRepository.findByGrade(grade).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> searchStudentsByName(String name) {
        log.info("Searching students by name: {}", name);
        return studentRepository.findByStudentNameContainingIgnoreCase(name).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private StudentDTO mapToDTO(Student student) {
        return StudentDTO.builder()
                .id(student.getId())
                .studentName(student.getStudentName())
                .grade(student.getGrade())
                .mobileNumber(student.getMobileNumber())
                .schoolName(student.getSchoolName())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }

    private Student mapToEntity(StudentDTO dto) {
        return Student.builder()
                .studentName(dto.getStudentName())
                .grade(dto.getGrade())
                .mobileNumber(dto.getMobileNumber())
                .schoolName(dto.getSchoolName())
                .build();
    }
}
