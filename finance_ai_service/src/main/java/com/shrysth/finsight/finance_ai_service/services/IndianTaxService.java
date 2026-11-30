package com.shrysth.finsight.finance_ai_service.services;

import com.shrysth.finsight.finance_ai_service.dtos.TaxCalculationResultDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TaxSimulationRequestDTO;
import com.shrysth.finsight.finance_ai_service.enums.AgeGroup;
import com.shrysth.finsight.finance_ai_service.enums.TaxRegime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class IndianTaxService {

    private static final BigDecimal NEW_REGIME_STD_DEDUCTION = new BigDecimal("75000");
    private static final BigDecimal OLD_REGIME_STD_DEDUCTION = new BigDecimal("50000");
    private static final BigDecimal MAX_80C_LIMIT = new BigDecimal("150000");
    private static final BigDecimal CESS_RATE = new BigDecimal("0.04");

    public TaxCalculationResultDTO simulateTax(TaxSimulationRequestDTO request) {
        BigDecimal grossIncome = safe(request.getGrossAnnualIncome());
        AgeGroup ageGroup = request.getAgeGroup() != null ? request.getAgeGroup() : AgeGroup.BELOW_60;

        BigDecimal capped80C = safe(request.getSection80CDeduction()).min(MAX_80C_LIMIT);
        BigDecimal ded80D = safe(request.getSection80DDeduction());
        BigDecimal hraOther = safe(request.getHraOrOtherDeductions());

        // 1. New Regime Calculation
        BigDecimal newTaxable = grossIncome.subtract(NEW_REGIME_STD_DEDUCTION).max(BigDecimal.ZERO);
        BigDecimal newTax = calculateNewRegimeTax(newTaxable);

        // 2. Old Regime Calculation
        BigDecimal totalOldDeductions = OLD_REGIME_STD_DEDUCTION.add(capped80C).add(ded80D).add(hraOther);
        BigDecimal oldTaxable = grossIncome.subtract(totalOldDeductions).max(BigDecimal.ZERO);
        BigDecimal oldTax = calculateOldRegimeTax(oldTaxable, ageGroup);

        // 3. Recommend Regime with Lower Tax Liability
        TaxRegime recommended = newTax.compareTo(oldTax) <= 0 ? TaxRegime.NEW : TaxRegime.OLD;
        BigDecimal savings = newTax.subtract(oldTax).abs();

        return TaxCalculationResultDTO.builder()
                .grossIncome(grossIncome.setScale(2, RoundingMode.HALF_UP))
                .newRegimeTaxableIncome(newTaxable.setScale(2, RoundingMode.HALF_UP))
                .newRegimeTotalTax(newTax)
                .oldRegimeTaxableIncome(oldTaxable.setScale(2, RoundingMode.HALF_UP))
                .oldRegimeTotalTax(oldTax)
                .recommendedRegime(recommended)
                .estimatedTaxSavings(savings)
                .build();
    }

    private BigDecimal calculateNewRegimeTax(BigDecimal taxableIncome) {
        BigDecimal twelveLakh = new BigDecimal("1200000");

        // Section 87A Rebate: Zero tax if net taxable income <= ₹12,00,000
        if (taxableIncome.compareTo(twelveLakh) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal slabTax = BigDecimal.ZERO;
        slabTax = slabTax.add(taxInBracket(taxableIncome, "400000", "800000", "0.05"));
        slabTax = slabTax.add(taxInBracket(taxableIncome, "800000", "1200000", "0.10"));
        slabTax = slabTax.add(taxInBracket(taxableIncome, "1200000", "1600000", "0.15"));
        slabTax = slabTax.add(taxInBracket(taxableIncome, "1600000", "2000000", "0.20"));
        slabTax = slabTax.add(taxInBracket(taxableIncome, "2000000", "2400000", "0.25"));
        slabTax = slabTax.add(taxAbove(taxableIncome, "2400000", "0.30"));

        // Marginal relief just above ₹12,00,000: tax cannot exceed income above ₹12L
        BigDecimal excessOver12L = taxableIncome.subtract(twelveLakh);
        if (slabTax.compareTo(excessOver12L) > 0) {
            slabTax = excessOver12L;
        }

        return applyCess(slabTax);
    }

    private BigDecimal calculateOldRegimeTax(BigDecimal taxableIncome, AgeGroup ageGroup) {
        // Section 87A Rebate under Old Regime: Zero tax if net taxable income <= ₹5,00,000
        if (taxableIncome.compareTo(new BigDecimal("500000")) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal slabTax = BigDecimal.ZERO;
        if (ageGroup == AgeGroup.BELOW_60) {
            slabTax = slabTax.add(taxInBracket(taxableIncome, "250000", "500000", "0.05"));
        } else if (ageGroup == AgeGroup.SENIOR_60_TO_80) {
            slabTax = slabTax.add(taxInBracket(taxableIncome, "300000", "500000", "0.05"));
        }
        // SUPER_SENIOR_80_PLUS has 0% tax up to ₹5,00,000

        slabTax = slabTax.add(taxInBracket(taxableIncome, "500000", "1000000", "0.20"));
        slabTax = slabTax.add(taxAbove(taxableIncome, "1000000", "0.30"));

        return applyCess(slabTax);
    }

    private BigDecimal taxInBracket(BigDecimal income, String lowerStr, String upperStr, String rateStr) {
        BigDecimal lower = new BigDecimal(lowerStr);
        BigDecimal upper = new BigDecimal(upperStr);
        if (income.compareTo(lower) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal taxableSlice = income.min(upper).subtract(lower);
        return taxableSlice.multiply(new BigDecimal(rateStr));
    }

    private BigDecimal taxAbove(BigDecimal income, String lowerStr, String rateStr) {
        BigDecimal lower = new BigDecimal(lowerStr);
        if (income.compareTo(lower) <= 0) {
            return BigDecimal.ZERO;
        }
        return income.subtract(lower).multiply(new BigDecimal(rateStr));
    }

    private BigDecimal applyCess(BigDecimal baseTax) {
        BigDecimal total = baseTax.add(baseTax.multiply(CESS_RATE));
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal safe(BigDecimal value) {
        return value != null ? value.max(BigDecimal.ZERO) : BigDecimal.ZERO;
    }
}