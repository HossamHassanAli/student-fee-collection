package com.feecollection.fee.service;

import com.feecollection.fee.dto.FeeCollectionRequest;
import com.feecollection.fee.dto.ReceiptDTO;

import java.math.BigDecimal;
import java.util.List;

public interface FeeService {

    ReceiptDTO collectFee(FeeCollectionRequest request);

    ReceiptDTO getReceiptById(Long id);

    ReceiptDTO getReceiptByNumber(String receiptNumber);

    List<ReceiptDTO> getAllReceipts();

    List<ReceiptDTO> getReceiptsByStudentId(Long studentId);

    List<ReceiptDTO> getReceiptsByAcademicYear(String academicYear);

    List<ReceiptDTO> getReceiptsByStudentAndYear(Long studentId, String academicYear);

    BigDecimal getTotalFeesPaidByStudent(Long studentId, String academicYear);
}
