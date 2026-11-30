package com.shrysth.finsight.finance_ai_service.transformers;

import com.shrysth.finsight.finance_ai_service.dtos.CategorySummaryDTO;
import com.shrysth.finsight.finance_ai_service.dtos.FinancialReportResponseDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TaxCalculationResultDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TransactionResponseDTO;
import com.shrysth.finsight.finance_ai_service.entities.CategorizedTransaction;
import com.shrysth.finsight.finance_ai_service.entities.FinancialReport;
import com.shrysth.finsight.finance_ai_service.enums.TransactionCategory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ReportTransformer {

    public TransactionResponseDTO toTransactionDTO(CategorizedTransaction tx) {
        return TransactionResponseDTO.builder()
                .id(tx.getId())
                .transactionDate(tx.getTransactionDate())
                .maskedDescription(tx.getMaskedDescription())
                .amount(tx.getAmount())
                .type(tx.getType())
                .category(tx.getCategory())
                .build();
    }

    public FinancialReportResponseDTO toReportDTO(
            FinancialReport report,
            TaxCalculationResultDTO taxComparison,
            boolean includeTransactions) {

        List<TransactionResponseDTO> txDtos = includeTransactions
                ? report.getTransactions().stream().map(this::toTransactionDTO).toList()
                : Collections.emptyList();

        List<CategorySummaryDTO> breakdown = includeTransactions
                ? buildCategoryBreakdown(report.getTransactions(), report.getTotalExpenses())
                : Collections.emptyList();

        return FinancialReportResponseDTO.builder()
                .id(report.getId())
                .userId(report.getUserId())
                .reportTitle(report.getReportTitle())
                .totalIncome(report.getTotalIncome())
                .totalExpenses(report.getTotalExpenses())
                .netSavings(report.getNetSavings())
                .appliedTaxRegime(report.getAppliedTaxRegime())
                .estimatedTaxLiability(report.getEstimatedTaxLiability())
                .taxComparison(taxComparison)
                .categoryBreakdown(breakdown)
                .aiSummaryAndTips(report.getAiSummaryAndTips())
                .transactions(txDtos)
                .createdAt(report.getCreatedAt())
                .build();
    }

    public List<CategorySummaryDTO> buildCategoryBreakdown(
            List<CategorizedTransaction> transactions,
            BigDecimal totalExpenses) {

        if (transactions == null || transactions.isEmpty()) {
            return Collections.emptyList();
        }

        Map<TransactionCategory, List<CategorizedTransaction>> grouped =
                transactions.stream().collect(Collectors.groupingBy(CategorizedTransaction::getCategory));

        return grouped.entrySet().stream()
                .map(entry -> {
                    TransactionCategory cat = entry.getKey();
                    List<CategorizedTransaction> items = entry.getValue();

                    BigDecimal debitSum = items.stream()
                            .filter(t -> "DEBIT".equalsIgnoreCase(t.getType()))
                            .map(CategorizedTransaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal creditSum = items.stream()
                            .filter(t -> "CREDIT".equalsIgnoreCase(t.getType()))
                            .map(CategorizedTransaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal sharePercent = (totalExpenses != null && totalExpenses.compareTo(BigDecimal.ZERO) > 0)
                            ? debitSum.multiply(new BigDecimal("100"))
                                    .divide(totalExpenses, 1, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    return CategorySummaryDTO.builder()
                            .category(cat)
                            .displayName(formatCategoryName(cat))
                            .transactionCount(items.size())
                            .totalDebit(debitSum.setScale(2, RoundingMode.HALF_UP))
                            .totalCredit(creditSum.setScale(2, RoundingMode.HALF_UP))
                            .shareOfExpensesPercent(sharePercent)
                            .build();
                })
                .sorted((a, b) -> b.getTotalDebit().compareTo(a.getTotalDebit()))
                .toList();
    }

    public String formatCategoryName(TransactionCategory category) {
        if (category == null) {
            return "Other";
        }
        return switch (category) {
            case SALARY_INCOME -> "Salary Income";
            case INVESTMENT_INCOME -> "Investment & Interest";
            case RENT_HOUSING -> "Rent & Housing";
            case UTILITIES_BILLS -> "Utilities & Bills";
            case GROCERIES -> "Groceries";
            case DINING_FOOD -> "Dining & Food";
            case TRANSPORT_FUEL -> "Transport & Fuel";
            case SHOPPING_RETAIL -> "Shopping & Retail";
            case HEALTHCARE_MEDICAL -> "Healthcare & Medical";
            case INSURANCE_PREMIUM -> "Insurance Premiums";
            case TAX_SAVING_80C -> "Tax Saving (80C)";
            case EMI_LOAN -> "EMI & Loans";
            case ENTERTAINMENT_SUBSCRIPTIONS -> "Entertainment & Subs";
            case TRANSFERS_UPI -> "UPI & Peer Transfers";
            case OTHER -> "ATM Cash & Other";
        };
    }
}