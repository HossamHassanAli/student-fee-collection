package com.feecollection.fee.controller;

import com.feecollection.fee.dto.ApiResponse;
import com.feecollection.fee.dto.FeeCollectionRequest;
import com.feecollection.fee.dto.ReceiptDTO;
import com.feecollection.fee.service.FeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/fees")
@RequiredArgsConstructor
@Tag(name = "Fee Collection", description = "APIs for collecting fees")
public class FeeController {

    private final FeeService feeService;

    @PostMapping("/collect")
    @Operation(summary = "Collect fee", description = "Collects fee from a student and generates a receipt")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Fee collected successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Student not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "Student service unavailable")
    })
    public ResponseEntity<ApiResponse<ReceiptDTO>> collectFee(
            @Valid @RequestBody FeeCollectionRequest request) {
        ReceiptDTO receipt = feeService.collectFee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fee collected successfully. Receipt generated.", receipt));
    }

    @GetMapping("/student/{studentId}/total")
    @Operation(summary = "Get total fees paid", description = "Gets total fees paid by a student for an academic year")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalFeesPaid(
            @Parameter(description = "Student ID") @PathVariable Long studentId,
            @Parameter(description = "Academic year (e.g., 2025-2026)") @RequestParam String academicYear) {
        BigDecimal total = feeService.getTotalFeesPaidByStudent(studentId, academicYear);
        return ResponseEntity.ok(ApiResponse.success(total));
    }
}
