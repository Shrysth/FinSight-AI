package com.shrysth.finsight.finance_ai_service.services;

import com.shrysth.finsight.finance_ai_service.clients.UserAuthClient;
import com.shrysth.finsight.finance_ai_service.dtos.*;
import com.shrysth.finsight.finance_ai_service.entities.CategorizedTransaction;
import com.shrysth.finsight.finance_ai_service.entities.FinancialReport;
import com.shrysth.finsight.finance_ai_service.enums.AgeGroup;
import com.shrysth.finsight.finance_ai_service.enums.TaxRegime;
import com.shrysth.finsight.finance_ai_service.enums.TransactionCategory;
import com.shrysth.finsight.finance_ai_service.exceptions.ResourceNotFoundException;
import com.shrysth.finsight.finance_ai_service.repositories.CategorizedTransactionRepository;
import com.shrysth.finsight.finance_ai_service.repositories.FinancialReportRepository;
import com.shrysth.finsight.finance_ai_service.transformers.ReportTransformer;
import com.shrysth.finsight.finance_ai_service.utils.PiiMasker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinanceOrchestratorService {

    private final UserAuthClient userAuthClient;
    private final PdfExtractionService pdfExtractionService;
    private final PiiMasker piiMasker;
    private final AiCategorizationService aiCategorizationService;
    private final IndianTaxService indianTaxService;
    private final PdfReportGeneratorService pdfReportGeneratorService;
    private final FinancialReportRepository reportRepository;
    private final CategorizedTransactionRepository transactionRepository;
    private final ReportTransformer reportTransformer;

    @Transactional
    public FinancialReport analyzeAndPersist(
            String userId,
            List<MultipartFile> files,
            List<String> passwords,
            String customTitle) {

        // 1. Fetch user's financial profile from user-auth-service via OpenFeign
        UserProfileDTO profile = fetchUserProfileSafely(userId);

        // 2. Extract text from uploaded PDF(s) & scrub all PII locally
        String rawText = pdfExtractionService.extractTextFromPdfs(files, passwords);
        String maskedText = piiMasker.maskSensitiveData(rawText);

        // 3. Send masked text to Gemini for structured categorization & tips
        AiBankAnalysisResult aiResult = aiCategorizationService.analyzeMaskedStatement(maskedText, profile);

        // 4. Build report & compute totals
        String title = (customTitle != null && !customTitle.isBlank())
                ? customTitle.trim()
                : "Financial Brief - " + LocalDate.now();

        TaxRegime preferredRegime = (profile != null && profile.getPreferredTaxRegime() != null)
                ? profile.getPreferredTaxRegime()
                : TaxRegime.NEW;

        FinancialReport report = FinancialReport.builder()
                .userId(userId)
                .reportTitle(title)
                .appliedTaxRegime(preferredRegime)
                .build();

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;
        BigDecimal detected80C = BigDecimal.ZERO;
        BigDecimal detected80D = BigDecimal.ZERO;
        BigDecimal detectedHra = BigDecimal.ZERO;

        if (aiResult != null && aiResult.transactions() != null) {
            for (AiCategorizedItem item : aiResult.transactions()) {
                BigDecimal amount = (item.amount() != null)
                        ? item.amount().abs().setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                String txType = "CREDIT".equalsIgnoreCase(item.type()) ? "CREDIT" : "DEBIT";
                TransactionCategory category = item.category() != null
                        ? item.category()
                        : TransactionCategory.OTHER;

                if ("CREDIT".equals(txType)) {
                    totalIncome = totalIncome.add(amount);
                } else {
                    totalExpenses = totalExpenses.add(amount);
                    if (category == TransactionCategory.TAX_SAVING_80C) {
                        detected80C = detected80C.add(amount);
                    } else if (category == TransactionCategory.INSURANCE_PREMIUM) {
                        detected80D = detected80D.add(amount);
                    } else if (category == TransactionCategory.RENT_HOUSING) {
                        detectedHra = detectedHra.add(amount);
                    }
                }

                CategorizedTransaction txEntity = CategorizedTransaction.builder()
                        .transactionDate(parseDateSafely(item.date()))
                        .maskedDescription(piiMasker.maskSensitiveData(item.description()))
                        .amount(amount)
                        .type(txType)
                        .category(category)
                        .build();

                report.addTransaction(txEntity);
            }
        }

        BigDecimal netSavings = totalIncome.subtract(totalExpenses);
        report.setTotalIncome(totalIncome.setScale(2, RoundingMode.HALF_UP));
        report.setTotalExpenses(totalExpenses.setScale(2, RoundingMode.HALF_UP));
        report.setNetSavings(netSavings.setScale(2, RoundingMode.HALF_UP));

        // 5. Run deterministic Indian Income Tax calculation
        BigDecimal grossAnnualIncome = (profile != null && profile.getAnnualSalary() != null
                && profile.getAnnualSalary().compareTo(BigDecimal.ZERO) > 0)
                ? profile.getAnnualSalary()
                : totalIncome;

        AgeGroup ageGroup = (profile != null && profile.getAgeGroup() != null)
                ? profile.getAgeGroup()
                : AgeGroup.BELOW_60;

        TaxCalculationResultDTO taxResult = indianTaxService.simulateTax(
                new TaxSimulationRequestDTO(grossAnnualIncome, ageGroup, detected80C, detected80D, detectedHra)
        );

        BigDecimal chosenTax = (preferredRegime == TaxRegime.OLD)
                ? taxResult.getOldRegimeTotalTax()
                : taxResult.getNewRegimeTotalTax();
        report.setEstimatedTaxLiability(chosenTax);

        String formattedTips = formatTips(aiResult != null ? aiResult.actionableTips() : null);
        report.setAiSummaryAndTips(formattedTips);

        // 6. Build category breakdown & generate downloadable OpenPDF brief
        List<CategorySummaryDTO> categoryBreakdown =
                reportTransformer.buildCategoryBreakdown(report.getTransactions(), report.getTotalExpenses());

        String fullName = profile != null ? profile.getFullName() : userId;
        byte[] pdfBytes = pdfReportGeneratorService.generateReportPdf(
                report, taxResult, categoryBreakdown, fullName);
        report.setPdfBytes(pdfBytes);

        return reportRepository.saveAndFlush(report);
    }

    @Transactional
    public FinancialReportResponseDTO analyzeAndReturnDto(
            String userId,
            List<MultipartFile> files,
            List<String> passwords,
            String customTitle) {
        FinancialReport saved = analyzeAndPersist(userId, files, passwords, customTitle);
        TaxCalculationResultDTO taxComparison = recomputeTaxForReport(saved, userId);
        return reportTransformer.toReportDTO(saved, taxComparison, true);
    }

    @Transactional(readOnly = true)
    public List<FinancialReportResponseDTO> getAllReportsForUser(String userId) {
        return reportRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(report -> reportTransformer.toReportDTO(report, null, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public FinancialReportResponseDTO getReportById(String reportId, String userId) {
        FinancialReport report = findOwnedReport(reportId, userId);
        TaxCalculationResultDTO taxComparison = recomputeTaxForReport(report, userId);
        return reportTransformer.toReportDTO(report, taxComparison, true);
    }

    @Transactional(readOnly = true)
    public byte[] getReportPdfBytes(String reportId, String userId) {
        FinancialReport report = findOwnedReport(reportId, userId);
        return report.getPdfBytes();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getTransactionsForReport(String reportId, String userId) {
        findOwnedReport(reportId, userId);
        return transactionRepository
                .findAllByReportIdAndReportUserIdOrderByTransactionDateDesc(reportId, userId)
                .stream()
                .map(reportTransformer::toTransactionDTO)
                .toList();
    }

    @Transactional
    public void deleteReport(String reportId, String userId) {
        FinancialReport report = findOwnedReport(reportId, userId);
        reportRepository.delete(report);
    }

    private FinancialReport findOwnedReport(String reportId, String userId) {
        return reportRepository.findByIdAndUserId(reportId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Financial report not found with id: " + reportId));
    }

    private UserProfileDTO fetchUserProfileSafely(String userId) {
        try {
            return userAuthClient.getCurrentUserProfile();
        } catch (Exception ex) {
            log.warn("Could not fetch profile from user-auth-service for userId={}; using defaults. Reason: {}",
                    userId, ex.getMessage());
            return null;
        }
    }

    private TaxCalculationResultDTO recomputeTaxForReport(FinancialReport report, String userId) {
        UserProfileDTO profile = fetchUserProfileSafely(userId);
        BigDecimal grossIncome = (profile != null && profile.getAnnualSalary() != null
                && profile.getAnnualSalary().compareTo(BigDecimal.ZERO) > 0)
                ? profile.getAnnualSalary()
                : report.getTotalIncome();
        AgeGroup ageGroup = (profile != null && profile.getAgeGroup() != null)
                ? profile.getAgeGroup()
                : AgeGroup.BELOW_60;
        return indianTaxService.simulateTax(
                new TaxSimulationRequestDTO(grossIncome, ageGroup, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        );
    }

    private LocalDate parseDateSafely(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(rawDate.trim());
        } catch (DateTimeParseException e) {
            return LocalDate.now();
        }
    }

    private String formatTips(List<String> tips) {
        if (tips == null || tips.isEmpty()) {
            return "1. Track recurring UPI expenses monthly.\n2. Review Section 80C/80D limits before March 31.";
        }
        return IntStream.range(0, tips.size())
                .mapToObj(i -> (i + 1) + ". " + tips.get(i))
                .collect(Collectors.joining("\n"));
    }
}