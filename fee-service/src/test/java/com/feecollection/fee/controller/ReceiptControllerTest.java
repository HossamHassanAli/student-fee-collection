package com.feecollection.fee.controller;

import com.feecollection.fee.dto.ReceiptDTO;
import com.feecollection.fee.exception.ResourceNotFoundException;
import com.feecollection.fee.service.FeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReceiptController.class)
class ReceiptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeeService feeService;

    private ReceiptDTO receiptDTO;

    @BeforeEach
    void setUp() {
        receiptDTO = ReceiptDTO.builder()
                .id(1L)
                .receiptNumber("RCP-2025-00001")
                .studentId(1L)
                .studentName("John Doe")
                .grade("10th")
                .schoolName("Springfield High School")
                .mobileNumber("9876543210")
                .feeType("Tuition Fee")
                .amount(new BigDecimal("5000.00"))
                .paymentMode("CASH")
                .paymentDate(LocalDateTime.now())
                .academicYear("2025-2026")
                .remarks("First installment")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/receipts - Get All Receipts")
    void getAllReceipts_Success() throws Exception {
        ReceiptDTO receipt2 = ReceiptDTO.builder()
                .id(2L)
                .receiptNumber("RCP-2025-00002")
                .studentId(2L)
                .studentName("Jane Doe")
                .feeType("Lab Fee")
                .amount(new BigDecimal("1000.00"))
                .build();

        List<ReceiptDTO> receipts = Arrays.asList(receiptDTO, receipt2);
        when(feeService.getAllReceipts()).thenReturn(receipts);

        mockMvc.perform(get("/api/v1/receipts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    @DisplayName("GET /api/v1/receipts/{id} - Get Receipt by ID")
    void getReceiptById_Success() throws Exception {
        when(feeService.getReceiptById(1L)).thenReturn(receiptDTO);

        mockMvc.perform(get("/api/v1/receipts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(1)))
                .andExpect(jsonPath("$.data.receiptNumber", is("RCP-2025-00001")))
                .andExpect(jsonPath("$.data.studentName", is("John Doe")));
    }

    @Test
    @DisplayName("GET /api/v1/receipts/{id} - Receipt Not Found")
    void getReceiptById_NotFound() throws Exception {
        when(feeService.getReceiptById(99L))
                .thenThrow(new ResourceNotFoundException("Receipt not found with ID: 99"));

        mockMvc.perform(get("/api/v1/receipts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)));
    }

    @Test
    @DisplayName("GET /api/v1/receipts/number/{receiptNumber} - Get Receipt by Number")
    void getReceiptByNumber_Success() throws Exception {
        when(feeService.getReceiptByNumber("RCP-2025-00001")).thenReturn(receiptDTO);

        mockMvc.perform(get("/api/v1/receipts/number/RCP-2025-00001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.receiptNumber", is("RCP-2025-00001")));
    }

    @Test
    @DisplayName("GET /api/v1/receipts/student/{studentId} - Get Receipts by Student")
    void getReceiptsByStudent_Success() throws Exception {
        when(feeService.getReceiptsByStudentId(1L)).thenReturn(List.of(receiptDTO));

        mockMvc.perform(get("/api/v1/receipts/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].studentId", is(1)));
    }

    @Test
    @DisplayName("GET /api/v1/receipts/academic-year/{academicYear} - Get Receipts by Academic Year")
    void getReceiptsByAcademicYear_Success() throws Exception {
        when(feeService.getReceiptsByAcademicYear("2025-2026")).thenReturn(List.of(receiptDTO));

        mockMvc.perform(get("/api/v1/receipts/academic-year/2025-2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    @DisplayName("GET /api/v1/receipts/student/{studentId}/year/{academicYear} - Get Receipts by Student and Year")
    void getReceiptsByStudentAndYear_Success() throws Exception {
        when(feeService.getReceiptsByStudentAndYear(1L, "2025-2026")).thenReturn(List.of(receiptDTO));

        mockMvc.perform(get("/api/v1/receipts/student/1/year/2025-2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
}
