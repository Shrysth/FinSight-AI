package com.shrysth.finsight.finance_ai_service.dtos;

import com.shrysth.finsight.finance_ai_service.enums.AgeGroup;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxSimulationRequestDTO {

    @NotNull(message = "Gross annual income is required")
    @DecimalMin(value = "0.0", message = "Income cannot be negative")
    private BigDecimal grossAnnualIncome;

    private AgeGroup ageGroup = AgeGroup.BELOW_60;

    // Optional deductions used when calculating Old Tax Regime
    private BigDecimal section80CDeduction = BigDecimal.ZERO;   // Up to ₹1,50,000 (PPF, ELSS, LIC)
    private BigDecimal section80DDeduction = BigDecimal.ZERO;   // Health insurance (₹25k / ₹50k)
    private BigDecimal hraOrOtherDeductions = BigDecimal.ZERO;  // HRA / Home Loan Interest
}