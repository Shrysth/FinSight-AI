package com.shrysth.finsight.finance_ai_service.controllers;

import com.shrysth.finsight.finance_ai_service.dtos.FinancialReportResponseDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TaxCalculationResultDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TaxSimulationRequestDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TransactionResponseDTO;
import com.shrysth.finsight.finance_ai_service.entities.FinancialReport;
import com.shrysth.finsight.finance_ai_service.services.FinanceOrchestratorService;
import com.shrysth.finsight.finance_ai_service.services.IndianTaxService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceOrchestratorService orchestratorService;
    private final IndianTaxService indianTaxService;

    // 1. Analyze bank statement PDF(s) and return structured JSON brief
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FinancialReportResponseDTO> analyzeStatements(
            @RequestHeader("X-User-Id") String userId,
            @RequestPart("files") List<MultipartFile> files,
            @RequestParam(value = "passwords", required = false) List<String> passwords,
            @RequestParam(value = "title", required = false) String title) {

        FinancialReportResponseDTO response =
                orchestratorService.analyzeAndReturnDto(userId, files, passwords, title);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Analyze bank statement PDF(s) and immediately download the generated PDF brief
    @PostMapping(value = "/analyze-and-download", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> analyzeAndDownloadPdf(
            @RequestHeader("X-User-Id") String userId,
            @RequestPart("files") List<MultipartFile> files,
            @RequestParam(value = "passwords", required = false) List<String> passwords,
            @RequestParam(value = "title", required = false) String title) {

        FinancialReport savedReport =
                orchestratorService.analyzeAndPersist(userId, files, passwords, title);
        return buildPdfDownloadResponse(savedReport.getPdfBytes(), savedReport.getId());
    }

    // 3. List all past financial reports for the authenticated user
    @GetMapping("/reports")
    public ResponseEntity<List<FinancialReportResponseDTO>> getAllReports(
            @RequestHeader("X-User-Id") String userId) {

        return ResponseEntity.ok(orchestratorService.getAllReportsForUser(userId));
    }

    // 4. Get full details + categorized transactions for a single report
    @GetMapping("/reports/{reportId}")
    public ResponseEntity<FinancialReportResponseDTO> getReportById(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String reportId) {

        return ResponseEntity.ok(orchestratorService.getReportById(reportId, userId));
    }

    // 5. Re-download the generated PDF brief for a previously saved report
    @GetMapping("/reports/{reportId}/download")
    public ResponseEntity<byte[]> downloadReportPdf(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String reportId) {

        byte[] pdfBytes = orchestratorService.getReportPdfBytes(reportId, userId);
        return buildPdfDownloadResponse(pdfBytes, reportId);
    }

    // 6. Fetch only the categorized transactions list for a report
    @GetMapping("/reports/{reportId}/transactions")
    public ResponseEntity<List<TransactionResponseDTO>> getReportTransactions(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String reportId) {

        return ResponseEntity.ok(orchestratorService.getTransactionsForReport(reportId, userId));
    }

    // 7. Standalone Indian Income Tax simulator (New vs. Old Regime)
    @PostMapping("/tax/simulate")
    public ResponseEntity<TaxCalculationResultDTO> simulateTax(
            @Valid @RequestBody TaxSimulationRequestDTO request) {

        return ResponseEntity.ok(indianTaxService.simulateTax(request));
    }

    // 8. Delete a report and its cascaded transactions
    @DeleteMapping("/reports/{reportId}")
    public ResponseEntity<Map<String,String>> deleteReport(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String reportId) {

        orchestratorService.deleteReport(reportId, userId);
        return ResponseEntity.ok(Map.of("message", "Financial report deleted successfully"));
    }

    private ResponseEntity<byte[]> buildPdfDownloadResponse(byte[] pdfBytes, String reportId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("FinSight_Brief_" + reportId + ".pdf")
                        .build()
        );
        headers.setContentLength(pdfBytes.length);
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}