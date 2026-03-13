package com.feecollection.student.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feecollection.student.dto.StudentDTO;
import com.feecollection.student.exception.ResourceNotFoundException;
import com.feecollection.student.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private StudentDTO studentDTO;

    @BeforeEach
    void setUp() {
        studentDTO = StudentDTO.builder()
                .id(1L)
                .studentName("John Doe")
                .grade("10th")
                .mobileNumber("9876543210")
                .schoolName("Springfield High School")
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/students - Create Student")
    void createStudent_Success() throws Exception {
        when(studentService.createStudent(any(StudentDTO.class))).thenReturn(studentDTO);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.studentName", is("John Doe")))
                .andExpect(jsonPath("$.data.grade", is("10th")));

        verify(studentService, times(1)).createStudent(any(StudentDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/students - Validation Error")
    void createStudent_ValidationError() throws Exception {
        StudentDTO invalidDTO = StudentDTO.builder()
                .studentName("")
                .grade("")
                .mobileNumber("123")
                .schoolName("")
                .build();

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    @DisplayName("GET /api/v1/students/{id} - Get Student by ID")
    void getStudentById_Success() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(studentDTO);

        mockMvc.perform(get("/api/v1/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(1)))
                .andExpect(jsonPath("$.data.studentName", is("John Doe")));
    }

    @Test
    @DisplayName("GET /api/v1/students/{id} - Student Not Found")
    void getStudentById_NotFound() throws Exception {
        when(studentService.getStudentById(99L))
                .thenThrow(new ResourceNotFoundException("Student not found with ID: 99"));

        mockMvc.perform(get("/api/v1/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    @DisplayName("GET /api/v1/students - Get All Students")
    void getAllStudents_Success() throws Exception {
        StudentDTO student2 = StudentDTO.builder()
                .id(2L)
                .studentName("Jane Doe")
                .grade("11th")
                .mobileNumber("9876543211")
                .schoolName("Springfield High School")
                .build();

        List<StudentDTO> students = Arrays.asList(studentDTO, student2);
        when(studentService.getAllStudents()).thenReturn(students);

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    @DisplayName("PUT /api/v1/students/{id} - Update Student")
    void updateStudent_Success() throws Exception {
        StudentDTO updatedDTO = StudentDTO.builder()
                .id(1L)
                .studentName("John Updated")
                .grade("11th")
                .mobileNumber("9876543210")
                .schoolName("New School")
                .build();

        when(studentService.updateStudent(eq(1L), any(StudentDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/v1/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.studentName", is("John Updated")));
    }

    @Test
    @DisplayName("DELETE /api/v1/students/{id} - Delete Student")
    void deleteStudent_Success() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/v1/students/1"))
                .andExpect(status().isNoContent());

        verify(studentService, times(1)).deleteStudent(1L);
    }

    @Test
    @DisplayName("GET /api/v1/students/search - Search Students")
    void searchStudents_Success() throws Exception {
        when(studentService.searchStudentsByName("John")).thenReturn(List.of(studentDTO));

        mockMvc.perform(get("/api/v1/students/search")
                        .param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
}
