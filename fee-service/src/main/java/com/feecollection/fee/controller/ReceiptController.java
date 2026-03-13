package com.feecollection.fee.controller;

import com.feecollection.fee.dto.ApiResponse;
import com.feecollection.fee.dto.ReceiptDTO;
import com.feecollection.fee.service.FeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/receipts")
@RequiredArgsConstructor
@Tag(name = "Receipt Management", description = "APIs for viewing receipts")
public class ReceiptController {

    private final FeeService feeService;

    @GetMapping
    @Operation(summary = "Get all receipts", description = "Retrieves all fee receipts")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Receipts retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<ReceiptDTO>>> getAllReceipts() {
        List<ReceiptDTO> receipts = feeService.getAllReceipts();
        return ResponseEntity.ok(ApiResponse.success(receipts));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get receipt by ID", description = "Retrieves a receipt by its unique identifier")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Receipt found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Receipt not found")
    })
    public ResponseEntity<ApiResponse<ReceiptDTO>> getReceiptById(
            @Parameter(description = "Receipt ID") @PathVariable Long id) {
        ReceiptDTO receipt = feeService.getReceiptById(id);
        return ResponseEntity.ok(ApiResponse.success(receipt));
    }

    @GetMapping("/number/{receiptNumber}")
    @Operation(summary = "Get receipt by number", description = "Retrieves a receipt by its receipt number")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Receipt found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Receipt not found")
    })
    public ResponseEntity<ApiResponse<ReceiptDTO>> getReceiptByNumber(
            @Parameter(description = "Receipt number") @PathVariable String receiptNumber) {
        ReceiptDTO receipt = feeService.getReceiptByNumber(receiptNumber);
        return ResponseEntity.ok(ApiResponse.success(receipt));
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get receipts by student", description = "Retrieves all receipts for a specific student")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Receipts retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<ReceiptDTO>>> getReceiptsByStudent(
            @Parameter(description = "Student ID") @PathVariable Long studentId) {
        List<ReceiptDTO> receipts = feeService.getReceiptsByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success(receipts));
    }

    @GetMapping("/academic-year/{academicYear}")
    @Operation(summary = "Get receipts by academic year", description = "Retrieves all receipts for a specific academic year")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Receipts retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<ReceiptDTO>>> getReceiptsByAcademicYear(
            @Parameter(description = "Academic year (e.g., 2025-2026)") @PathVariable String academicYear) {
        List<ReceiptDTO> receipts = feeService.getReceiptsByAcademicYear(academicYear);
        return ResponseEntity.ok(ApiResponse.success(receipts));
    }

    @GetMapping("/student/{studentId}/year/{academicYear}")
    @Operation(summary = "Get receipts by student and year", description = "Retrieves all receipts for a student in a specific academic year")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Receipts retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<ReceiptDTO>>> getReceiptsByStudentAndYear(
            @Parameter(description = "Student ID") @PathVariable Long studentId,
            @Parameter(description = "Academic year") @PathVariable String academicYear) {
        List<ReceiptDTO> receipts = feeService.getReceiptsByStudentAndYear(studentId, academicYear);
        return ResponseEntity.ok(ApiResponse.success(receipts));
    }
}
