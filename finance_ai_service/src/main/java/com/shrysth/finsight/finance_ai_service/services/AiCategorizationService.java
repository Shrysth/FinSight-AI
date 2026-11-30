package com.shrysth.finsight.finance_ai_service.services;

import com.shrysth.finsight.finance_ai_service.dtos.AiBankAnalysisResult;
import com.shrysth.finsight.finance_ai_service.dtos.UserProfileDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiCategorizationService {

    private final ChatClient chatClient;

    // Guardrail to stay well within Gemini Free Tier context/token limits per request
    private static final int MAX_STATEMENT_CHARS = 35_000;

    public AiBankAnalysisResult analyzeMaskedStatement(String maskedStatementText, UserProfileDTO userProfile) {
        String truncatedText = maskedStatementText.length() > MAX_STATEMENT_CHARS
                ? maskedStatementText.substring(0, MAX_STATEMENT_CHARS)
                : maskedStatementText;

        String regimeContext = (userProfile != null && userProfile.getPreferredTaxRegime() != null)
                ? userProfile.getPreferredTaxRegime().name()
                : "NEW";

        log.info("Sending {} chars of PII-masked bank statement to Gemini for categorization", truncatedText.length());

        return chatClient.prompt()
                .user(u -> u.text("""
                        Analyze the following PII-masked Indian bank statement text.
                        The user's preferred Indian Income Tax Regime is: {regime}.

                        Instructions:
                        1. Extract every debit and credit transaction row accurately.
                        2. Ignore opening/closing balance summary lines—only extract actual transactions.
                        3. Format dates as YYYY-MM-DD (if year is ambiguous, infer from statement header).
                        4. Classify each transaction into the closest TransactionCategory enum value.
                        5. Provide 3 to 5 concise, practical money-saving and Indian tax-planning tips based on these exact spending patterns.

                        Masked Bank Statement:
                        {statement}
                        """)
                        .param("regime", regimeContext)
                        .param("statement", truncatedText))
                .call()
                .entity(AiBankAnalysisResult.class);
    }
}