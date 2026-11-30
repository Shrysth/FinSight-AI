package com.shrysth.finsight.finance_ai_service.repositories;

import com.shrysth.finsight.finance_ai_service.entities.CategorizedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategorizedTransactionRepository extends JpaRepository<CategorizedTransaction, String> {

    List<CategorizedTransaction> findAllByReportIdAndReportUserIdOrderByTransactionDateDesc(String reportId, String userId);
}