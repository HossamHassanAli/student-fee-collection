package com.feecollection.fee.service;

import com.feecollection.fee.client.StudentClient;
import com.feecollection.fee.dto.FeeCollectionRequest;
import com.feecollection.fee.dto.ReceiptDTO;
import com.feecollection.fee.dto.StudentDTO;
import com.feecollection.fee.entity.Receipt;
import com.feecollection.fee.exception.ResourceNotFoundException;
import com.feecollection.fee.repository.ReceiptRepository;
import com.feecollection.fee.service.impl.FeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeeServiceImplTest {

    @Mock
    private ReceiptRepository receiptRepository;

    @Mock
    private StudentClient studentClient;

    @InjectMocks
    private FeeServiceImpl feeService;

    private StudentDTO studentDTO;
    private FeeCollectionRequest feeRequest;
    private Receipt receipt;

    @BeforeEach
    void setUp() {
        studentDTO = StudentDTO.builder()
                .id(1L)
                .studentName("John Doe")
                .grade("10th")
                .mobileNumber("9876543210")
                .schoolName("Springfield High School")
                .build();

        feeRequest = FeeCollectionRequest.builder()
                .studentId(1L)
                .feeType("Tuition Fee")
                .amount(new BigDecimal("5000.00"))
                .paymentMode("CASH")
                .academicYear("2025-2026")
                .remarks("First installment")
                .build();

        receipt = Receipt.builder()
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
    @DisplayName("Should collect fee and generate receipt successfully")
    void collectFee_Success() {
        when(studentClient.getStudentById(1L)).thenReturn(studentDTO);
        when(receiptRepository.save(any(Receipt.class))).thenReturn(receipt);

        ReceiptDTO result = feeService.collectFee(feeRequest);

        assertThat(result).isNotNull();
        assertThat(result.getStudentName()).isEqualTo("John Doe");
        assertThat(result.getFeeType()).isEqualTo("Tuition Fee");
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
        verify(studentClient, times(1)).getStudentById(1L);
        verify(receiptRepository, times(1)).save(any(Receipt.class));
    }

    @Test
    @DisplayName("Should get receipt by ID successfully")
    void getReceiptById_Success() {
        when(receiptRepository.findById(1L)).thenReturn(Optional.of(receipt));

        ReceiptDTO result = feeService.getReceiptById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getReceiptNumber()).isEqualTo("RCP-2025-00001");
    }

    @Test
    @DisplayName("Should throw exception when receipt not found")
    void getReceiptById_NotFound_ThrowsException() {
        when(receiptRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> feeService.getReceiptById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("Should get all receipts successfully")
    void getAllReceipts_Success() {
        Receipt receipt2 = Receipt.builder()
                .id(2L)
                .receiptNumber("RCP-2025-00002")
                .studentId(2L)
                .studentName("Jane Doe")
                .grade("11th")
                .schoolName("Springfield High School")
                .feeType("Lab Fee")
                .amount(new BigDecimal("1000.00"))
                .paymentMode("UPI")
                .paymentDate(LocalDateTime.now())
                .academicYear("2025-2026")
                .build();

        when(receiptRepository.findAll()).thenReturn(Arrays.asList(receipt, receipt2));

        List<ReceiptDTO> result = feeService.getAllReceipts();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Should get receipts by student ID")
    void getReceiptsByStudentId_Success() {
        when(receiptRepository.findByStudentIdOrderByPaymentDateDesc(1L))
                .thenReturn(List.of(receipt));

        List<ReceiptDTO> result = feeService.getReceiptsByStudentId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should get receipts by academic year")
    void getReceiptsByAcademicYear_Success() {
        when(receiptRepository.findByAcademicYear("2025-2026"))
                .thenReturn(List.of(receipt));

        List<ReceiptDTO> result = feeService.getReceiptsByAcademicYear("2025-2026");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAcademicYear()).isEqualTo("2025-2026");
    }

    @Test
    @DisplayName("Should calculate total fees paid by student")
    void getTotalFeesPaidByStudent_Success() {
        when(receiptRepository.getTotalFeesPaidByStudentAndYear(1L, "2025-2026"))
                .thenReturn(new BigDecimal("6000.00"));

        BigDecimal result = feeService.getTotalFeesPaidByStudent(1L, "2025-2026");

        assertThat(result).isEqualByComparingTo(new BigDecimal("6000.00"));
    }

    @Test
    @DisplayName("Should get receipt by receipt number")
    void getReceiptByNumber_Success() {
        when(receiptRepository.findByReceiptNumber("RCP-2025-00001"))
                .thenReturn(Optional.of(receipt));

        ReceiptDTO result = feeService.getReceiptByNumber("RCP-2025-00001");

        assertThat(result).isNotNull();
        assertThat(result.getReceiptNumber()).isEqualTo("RCP-2025-00001");
    }
}
