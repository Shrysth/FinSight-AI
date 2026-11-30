package com.shrysth.finsight.finance_ai_service.dtos;

import com.shrysth.finsight.finance_ai_service.enums.TransactionCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategorySummaryDTO {
    private TransactionCategory category;
    private String displayName;
    private int transactionCount;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal shareOfExpensesPercent;
}