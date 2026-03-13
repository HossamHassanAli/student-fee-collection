package com.feecollection.student.service;

import com.feecollection.student.dto.StudentDTO;
import com.feecollection.student.entity.Student;
import com.feecollection.student.exception.DuplicateResourceException;
import com.feecollection.student.exception.ResourceNotFoundException;
import com.feecollection.student.repository.StudentRepository;
import com.feecollection.student.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    private Student student;
    private StudentDTO studentDTO;

    @BeforeEach
    void setUp() {
        student = Student.builder()
                .id(1L)
                .studentName("John Doe")
                .grade("10th")
                .mobileNumber("9876543210")
                .schoolName("Springfield High School")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        studentDTO = StudentDTO.builder()
                .studentName("John Doe")
                .grade("10th")
                .mobileNumber("9876543210")
                .schoolName("Springfield High School")
                .build();
    }

    @Test
    @DisplayName("Should create student successfully")
    void createStudent_Success() {
        when(studentRepository.existsByMobileNumber(studentDTO.getMobileNumber())).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(student);

        StudentDTO result = studentService.createStudent(studentDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStudentName()).isEqualTo("John Doe");
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    @DisplayName("Should throw exception when creating student with duplicate mobile number")
    void createStudent_DuplicateMobile_ThrowsException() {
        when(studentRepository.existsByMobileNumber(studentDTO.getMobileNumber())).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(studentDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Should get student by ID successfully")
    void getStudentById_Success() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentDTO result = studentService.getStudentById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStudentName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should throw exception when student not found")
    void getStudentById_NotFound_ThrowsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("Should get all students successfully")
    void getAllStudents_Success() {
        Student student2 = Student.builder()
                .id(2L)
                .studentName("Jane Doe")
                .grade("11th")
                .mobileNumber("9876543211")
                .schoolName("Springfield High School")
                .build();

        when(studentRepository.findAll()).thenReturn(Arrays.asList(student, student2));

        List<StudentDTO> result = studentService.getAllStudents();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStudentName()).isEqualTo("John Doe");
        assertThat(result.get(1).getStudentName()).isEqualTo("Jane Doe");
    }

    @Test
    @DisplayName("Should update student successfully")
    void updateStudent_Success() {
        StudentDTO updateDTO = StudentDTO.builder()
                .studentName("John Updated")
                .grade("11th")
                .mobileNumber("9876543210")
                .schoolName("New School")
                .build();

        Student updatedStudent = Student.builder()
                .id(1L)
                .studentName("John Updated")
                .grade("11th")
                .mobileNumber("9876543210")
                .schoolName("New School")
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenReturn(updatedStudent);

        StudentDTO result = studentService.updateStudent(1L, updateDTO);

        assertThat(result.getStudentName()).isEqualTo("John Updated");
        assertThat(result.getGrade()).isEqualTo("11th");
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    @DisplayName("Should delete student successfully")
    void deleteStudent_Success() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(1L);

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent student")
    void deleteStudent_NotFound_ThrowsException() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> studentService.deleteStudent(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(studentRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should search students by name")
    void searchStudentsByName_Success() {
        when(studentRepository.findByStudentNameContainingIgnoreCase("John"))
                .thenReturn(List.of(student));

        List<StudentDTO> result = studentService.searchStudentsByName("John");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentName()).isEqualTo("John Doe");
    }
}
