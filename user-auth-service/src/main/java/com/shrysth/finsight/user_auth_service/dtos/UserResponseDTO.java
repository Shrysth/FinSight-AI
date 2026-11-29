package com.shrysth.finsight.user_auth_service.dtos;

import java.math.BigDecimal;

import com.shrysth.finsight.user_auth_service.enums.AgeGroup;
import com.shrysth.finsight.user_auth_service.enums.Role;
import com.shrysth.finsight.user_auth_service.enums.TaxRegime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserResponseDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private Role role;
    private BigDecimal annualSalary;
    private TaxRegime preferredTaxRegime;
    private AgeGroup ageGroup;
}