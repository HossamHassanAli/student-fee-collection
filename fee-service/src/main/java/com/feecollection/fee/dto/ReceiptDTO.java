package com.feecollection.fee.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptDTO {

    private Long id;
    private String receiptNumber;
    private Long studentId;
    private String studentName;
    private String grade;
    private String schoolName;
    private String mobileNumber;
    private String feeType;
    private BigDecimal amount;
    private String paymentMode;
    private LocalDateTime paymentDate;
    private String academicYear;
    private String remarks;
    private LocalDateTime createdAt;
}
