package com.feecollection.fee.service.impl;

import com.feecollection.fee.client.StudentClient;
import com.feecollection.fee.dto.FeeCollectionRequest;
import com.feecollection.fee.dto.ReceiptDTO;
import com.feecollection.fee.dto.StudentDTO;
import com.feecollection.fee.entity.Receipt;
import com.feecollection.fee.exception.ResourceNotFoundException;
import com.feecollection.fee.repository.ReceiptRepository;
import com.feecollection.fee.service.FeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeeServiceImpl implements FeeService {

    private final ReceiptRepository receiptRepository;
    private final StudentClient studentClient;
    
    private static final AtomicLong receiptCounter = new AtomicLong(0);

    @Override
    public ReceiptDTO collectFee(FeeCollectionRequest request) {
        log.info("Collecting fee for student ID: {}", request.getStudentId());

        // Fetch student details from Student Service
        StudentDTO student = studentClient.getStudentById(request.getStudentId());
        log.info("Student found: {}", student.getStudentName());

        // Generate receipt number
        String receiptNumber = generateReceiptNumber();

        // Create receipt
        Receipt receipt = Receipt.builder()
                .receiptNumber(receiptNumber)
                .studentId(student.getId())
                .studentName(student.getStudentName())
                .grade(student.getGrade())
                .schoolName(student.getSchoolName())
                .mobileNumber(student.getMobileNumber())
                .feeType(request.getFeeType())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .paymentDate(LocalDateTime.now())
                .academicYear(request.getAcademicYear())
                .remarks(request.getRemarks())
                .build();

        Receipt savedReceipt = receiptRepository.save(receipt);
        log.info("Receipt generated: {}", receiptNumber);

        return mapToDTO(savedReceipt);
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptDTO getReceiptById(Long id) {
        log.info("Fetching receipt with ID: {}", id);
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found with ID: " + id));
        return mapToDTO(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptDTO getReceiptByNumber(String receiptNumber) {
        log.info("Fetching receipt with number: {}", receiptNumber);
        Receipt receipt = receiptRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found with number: " + receiptNumber));
        return mapToDTO(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptDTO> getAllReceipts() {
        log.info("Fetching all receipts");
        return receiptRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptDTO> getReceiptsByStudentId(Long studentId) {
        log.info("Fetching receipts for student ID: {}", studentId);
        return receiptRepository.findByStudentIdOrderByPaymentDateDesc(studentId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptDTO> getReceiptsByAcademicYear(String academicYear) {
        log.info("Fetching receipts for academic year: {}", academicYear);
        return receiptRepository.findByAcademicYear(academicYear).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptDTO> getReceiptsByStudentAndYear(Long studentId, String academicYear) {
        log.info("Fetching receipts for student ID: {} and academic year: {}", studentId, academicYear);
        return receiptRepository.findByStudentIdAndAcademicYear(studentId, academicYear).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalFeesPaidByStudent(Long studentId, String academicYear) {
        log.info("Calculating total fees paid by student ID: {} for year: {}", studentId, academicYear);
        return receiptRepository.getTotalFeesPaidByStudentAndYear(studentId, academicYear);
    }

    private String generateReceiptNumber() {
        int year = Year.now().getValue();
        long counter = receiptCounter.incrementAndGet();
        return String.format("RCP-%d-%05d", year, counter);
    }

    private ReceiptDTO mapToDTO(Receipt receipt) {
        return ReceiptDTO.builder()
                .id(receipt.getId())
                .receiptNumber(receipt.getReceiptNumber())
                .studentId(receipt.getStudentId())
                .studentName(receipt.getStudentName())
                .grade(receipt.getGrade())
                .schoolName(receipt.getSchoolName())
                .mobileNumber(receipt.getMobileNumber())
                .feeType(receipt.getFeeType())
                .amount(receipt.getAmount())
                .paymentMode(receipt.getPaymentMode())
                .paymentDate(receipt.getPaymentDate())
                .academicYear(receipt.getAcademicYear())
                .remarks(receipt.getRemarks())
                .createdAt(receipt.getCreatedAt())
                .build();
    }
}
