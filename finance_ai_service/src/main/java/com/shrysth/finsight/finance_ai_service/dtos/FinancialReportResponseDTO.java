package com.shrysth.finsight.finance_ai_service.dtos;

import com.shrysth.finsight.finance_ai_service.enums.TaxRegime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialReportResponseDTO {
    private String id;
    private String userId;
    private String reportTitle;
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netSavings;
    private TaxRegime appliedTaxRegime;
    private BigDecimal estimatedTaxLiability;
    private TaxCalculationResultDTO taxComparison;
    private String aiSummaryAndTips;
    private List<TransactionResponseDTO> transactions;
    private LocalDateTime createdAt;
    private List<CategorySummaryDTO> categoryBreakdown;
}