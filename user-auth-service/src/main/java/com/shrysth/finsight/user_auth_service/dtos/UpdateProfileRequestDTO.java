package com.shrysth.finsight.user_auth_service.dtos;

import java.math.BigDecimal;

import com.shrysth.finsight.user_auth_service.enums.AgeGroup;
import com.shrysth.finsight.user_auth_service.enums.TaxRegime;

import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpdateProfileRequestDTO {

    private String fullName;

    @DecimalMin(value = "0.0", inclusive = true, message = "Annual salary cannot be negative")
    private BigDecimal annualSalary;

    private TaxRegime preferredTaxRegime;

    private AgeGroup ageGroup;
}