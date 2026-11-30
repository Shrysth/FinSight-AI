package com.shrysth.finsight.finance_ai_service.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.shrysth.finsight.finance_ai_service.enums.TransactionCategory;

import java.math.BigDecimal;

public record AiCategorizedItem(
        @JsonPropertyDescription("Transaction date in YYYY-MM-DD format")
        String date,

        @JsonPropertyDescription("Cleaned merchant or narration description")
        String description,

        @JsonPropertyDescription("Positive numeric transaction amount")
        BigDecimal amount,

        @JsonPropertyDescription("Must be either CREDIT or DEBIT")
        String type,

        @JsonPropertyDescription("Best matching financial category from the enum")
        TransactionCategory category
) {}