package com.shrysth.finsight.finance_ai_service.dtos;

import com.shrysth.finsight.finance_ai_service.enums.AgeGroup;
import com.shrysth.finsight.finance_ai_service.enums.TaxRegime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private BigDecimal annualSalary;
    private TaxRegime preferredTaxRegime;
    private AgeGroup ageGroup;
}