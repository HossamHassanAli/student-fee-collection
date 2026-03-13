package com.feecollection.fee.repository;

import com.feecollection.fee.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

    Optional<Receipt> findByReceiptNumber(String receiptNumber);

    List<Receipt> findByStudentId(Long studentId);

    List<Receipt> findByStudentIdOrderByPaymentDateDesc(Long studentId);

    List<Receipt> findByAcademicYear(String academicYear);

    List<Receipt> findByFeeType(String feeType);

    List<Receipt> findByPaymentDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT r FROM Receipt r WHERE r.studentId = :studentId AND r.academicYear = :academicYear")
    List<Receipt> findByStudentIdAndAcademicYear(@Param("studentId") Long studentId, 
                                                   @Param("academicYear") String academicYear);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM Receipt r WHERE r.studentId = :studentId AND r.academicYear = :academicYear")
    java.math.BigDecimal getTotalFeesPaidByStudentAndYear(@Param("studentId") Long studentId, 
                                                           @Param("academicYear") String academicYear);
}
