package com.shrysth.finsight.finance_ai_service.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

public record AiBankAnalysisResult(
        @JsonPropertyDescription("List of all extracted and categorized transactions from the statement")
        List<AiCategorizedItem> transactions,

        @JsonPropertyDescription("3 to 5 concise, actionable personal finance and tax-saving tips tailored to the user's spending habits in India")
        List<String> actionableTips
) {}