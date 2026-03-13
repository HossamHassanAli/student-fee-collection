package com.feecollection.fee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeCollectionRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Fee type is required")
    private String feeType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Amount format is invalid")
    private BigDecimal amount;

    @NotBlank(message = "Payment mode is required")
    @Pattern(regexp = "^(CASH|CARD|UPI|CHEQUE|BANK_TRANSFER|ONLINE)$", 
             message = "Payment mode must be one of: CASH, CARD, UPI, CHEQUE, BANK_TRANSFER, ONLINE")
    private String paymentMode;

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must be in format YYYY-YYYY (e.g., 2025-2026)")
    private String academicYear;

    @Size(max = 500, message = "Remarks must not exceed 500 characters")
    private String remarks;
}
