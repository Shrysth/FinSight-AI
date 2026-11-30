package com.shrysth.finsight.finance_ai_service.dtos;

import com.shrysth.finsight.finance_ai_service.enums.TransactionCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseDTO {
    private String id;
    private LocalDate transactionDate;
    private String maskedDescription;
    private BigDecimal amount;
    private String type;
    private TransactionCategory category;
}