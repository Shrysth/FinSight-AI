package com.shrysth.finsight.finance_ai_service.repositories;

import com.shrysth.finsight.finance_ai_service.entities.FinancialReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialReportRepository extends JpaRepository<FinancialReport, String> {

    List<FinancialReport> findAllByUserIdOrderByCreatedAtDesc(String userId);

    Optional<FinancialReport> findByIdAndUserId(String id, String userId);
}