package com.shrysth.finsight.finance_ai_service.dtos;

import com.shrysth.finsight.finance_ai_service.enums.TaxRegime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxCalculationResultDTO {
    private BigDecimal grossIncome;
    private BigDecimal newRegimeTaxableIncome;
    private BigDecimal newRegimeTotalTax;       // Includes 4% Cess & Sec 87A rebate
    private BigDecimal oldRegimeTaxableIncome;
    private BigDecimal oldRegimeTotalTax;       // Includes 4% Cess & Sec 87A rebate
    private TaxRegime recommendedRegime;
    private BigDecimal estimatedTaxSavings;
}