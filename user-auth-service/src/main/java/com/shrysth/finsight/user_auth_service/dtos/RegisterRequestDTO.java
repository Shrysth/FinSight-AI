package com.shrysth.finsight.user_auth_service.dtos;

import java.math.BigDecimal;

import com.shrysth.finsight.user_auth_service.enums.AgeGroup;
import com.shrysth.finsight.user_auth_service.enums.TaxRegime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RegisterRequestDTO {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    private String username;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    @NotNull(message = "Annual salary is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Annual salary cannot be negative")
    private BigDecimal annualSalary;

    private TaxRegime preferredTaxRegime; // Defaults to NEW if null

    private AgeGroup ageGroup; // Defaults to BELOW_60 if null
}