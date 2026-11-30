package com.shrysth.finsight.finance_ai_service.services;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.shrysth.finsight.finance_ai_service.dtos.CategorySummaryDTO;
import com.shrysth.finsight.finance_ai_service.dtos.TaxCalculationResultDTO;
import com.shrysth.finsight.finance_ai_service.entities.CategorizedTransaction;
import com.shrysth.finsight.finance_ai_service.entities.FinancialReport;
import com.shrysth.finsight.finance_ai_service.exceptions.PdfProcessingException;
import com.shrysth.finsight.finance_ai_service.transformers.ReportTransformer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfReportGeneratorService {

    private final ReportTransformer reportTransformer;

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(20, 45, 90));
    private static final Font SUBTITLE_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
    private static final Font SECTION_FONT = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(20, 45, 90));
    private static final Font TABLE_HEADER_FONT = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font BODY_FONT = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private static final Font BOLD_BODY_FONT = new Font(Font.HELVETICA, 9, Font.BOLD, Color.BLACK);
    private static final Color HEADER_BG = new Color(30, 64, 124);
    private static final Color ALT_ROW_BG = new Color(243, 246, 251);

    public byte[] generateReportPdf(
            FinancialReport report,
            TaxCalculationResultDTO taxResult,
            List<CategorySummaryDTO> categoryBreakdown,
            String userFullName) {

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             Document document = new Document(PageSize.A4, 36, 36, 36, 36)) {

            PdfWriter.getInstance(document, baos);
            document.open();

            // 1. Header Banner
            Paragraph title = new Paragraph("FinSight AI — Personal Finance & Tax Brief", TITLE_FONT);
            title.setSpacingAfter(4f);
            document.add(title);

            String clientName = (userFullName != null && !userFullName.isBlank()) ? userFullName : report.getUserId();
            Paragraph meta = new Paragraph(
                    "Prepared for: " + clientName + "   |   Report: " + report.getReportTitle(),
                    SUBTITLE_FONT);
            meta.setSpacingAfter(14f);
            document.add(meta);

            // 2. Cash-Flow Summary Section
            document.add(createSectionHeading("1. Cash-Flow Summary"));
            PdfPTable summaryTable = new PdfPTable(3);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingAfter(14f);

            addHeaderCell(summaryTable, "Total Inflow (Credits)");
            addHeaderCell(summaryTable, "Total Outflow (Debits)");
            addHeaderCell(summaryTable, "Net Savings");

            addBodyCell(summaryTable, "INR " + report.getTotalIncome(), false);
            addBodyCell(summaryTable, "INR " + report.getTotalExpenses(), false);
            addBodyCell(summaryTable, "INR " + report.getNetSavings(), false);
            document.add(summaryTable);

            // 3. Category-Wise Spending & Income Breakdown
            document.add(createSectionHeading("2. Category-Wise Breakdown"));
            PdfPTable catTable = new PdfPTable(new float[]{2.8f, 1.0f, 1.8f, 1.8f, 1.3f});
            catTable.setWidthPercentage(100);
            catTable.setSpacingAfter(14f);

            addHeaderCell(catTable, "Category");
            addHeaderCell(catTable, "Txns");
            addHeaderCell(catTable, "Outflow (INR)");
            addHeaderCell(catTable, "Inflow (INR)");
            addHeaderCell(catTable, "Spend %");

            int catRow = 0;
            for (CategorySummaryDTO item : categoryBreakdown) {
                boolean shaded = (catRow++ % 2 == 1);
                addBodyCell(catTable, item.getDisplayName(), shaded);
                addBodyCell(catTable, String.valueOf(item.getTransactionCount()), shaded);
                addBodyCell(catTable, item.getTotalDebit().toPlainString(), shaded);
                addBodyCell(catTable, item.getTotalCredit().toPlainString(), shaded);
                addBodyCell(catTable, item.getShareOfExpensesPercent().toPlainString() + "%", shaded);
            }
            document.add(catTable);

            // 4. Indian Income Tax Comparison Section
            document.add(createSectionHeading("3. Indian Income Tax Assessment (FY 2026-27)"));
            PdfPTable taxTable = new PdfPTable(2);
            taxTable.setWidthPercentage(100);
            taxTable.setSpacingAfter(14f);

            addHeaderCell(taxTable, "Tax Metric");
            addHeaderCell(taxTable, "Computed Value");

            addKeyValueRow(taxTable, "Annualized Gross Income", "INR " + taxResult.getGrossIncome(), false);
            addKeyValueRow(taxTable, "New Regime Tax (u/s 115BAC)", "INR " + taxResult.getNewRegimeTotalTax(), true);
            addKeyValueRow(taxTable, "Old Regime Tax (with eligible deductions)", "INR " + taxResult.getOldRegimeTotalTax(), false);
            addKeyValueRow(taxTable, "Recommended Tax Regime", taxResult.getRecommendedRegime().name() + " REGIME", true);
            addKeyValueRow(taxTable, "Potential Tax Savings", "INR " + taxResult.getEstimatedTaxSavings(), false);
            document.add(taxTable);

            // 5. AI Actionable Recommendations
            document.add(createSectionHeading("4. AI Financial & Tax Recommendations"));
            Paragraph tipsPara = new Paragraph(
                    report.getAiSummaryAndTips() != null ? report.getAiSummaryAndTips() : "No recommendations generated.",
                    BODY_FONT);
            tipsPara.setLeading(14f);
            tipsPara.setSpacingAfter(14f);
            document.add(tipsPara);

            // 6. Categorized Transactions Table
            document.add(createSectionHeading("5. Categorized Transaction Ledger (PII Scrubbed)"));
            PdfPTable txTable = new PdfPTable(new float[]{1.3f, 3.3f, 2.3f, 1.0f, 1.5f});
            txTable.setWidthPercentage(100);

            addHeaderCell(txTable, "Date");
            addHeaderCell(txTable, "Description");
            addHeaderCell(txTable, "Category");
            addHeaderCell(txTable, "Type");
            addHeaderCell(txTable, "Amount (INR)");

            DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
            int rowIdx = 0;
            for (CategorizedTransaction tx : report.getTransactions()) {
                boolean shaded = (rowIdx++ % 2 == 1);
                addBodyCell(txTable, tx.getTransactionDate().format(fmt), shaded);
                addBodyCell(txTable, tx.getMaskedDescription(), shaded);
                addBodyCell(txTable, reportTransformer.formatCategoryName(tx.getCategory()), shaded);
                addBodyCell(txTable, tx.getType(), shaded);
                addBodyCell(txTable, tx.getAmount().toPlainString(), shaded);
            }
            document.add(txTable);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new PdfProcessingException("Failed to generate PDF financial brief", e);
        }
    }

    private Paragraph createSectionHeading(String text) {
        Paragraph p = new Paragraph(text, SECTION_FONT);
        p.setSpacingBefore(6f);
        p.setSpacingAfter(6f);
        return p;
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, TABLE_HEADER_FONT));
        cell.setBackgroundColor(HEADER_BG);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text, boolean shaded) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", BODY_FONT));
        if (shaded) {
            cell.setBackgroundColor(ALT_ROW_BG);
        }
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private void addKeyValueRow(PdfPTable table, String key, String value, boolean shaded) {
        PdfPCell keyCell = new PdfPCell(new Phrase(key, BOLD_BODY_FONT));
        PdfPCell valCell = new PdfPCell(new Phrase(value, BODY_FONT));
        if (shaded) {
            keyCell.setBackgroundColor(ALT_ROW_BG);
            valCell.setBackgroundColor(ALT_ROW_BG);
        }
        keyCell.setPadding(5f);
        valCell.setPadding(5f);
        table.addCell(keyCell);
        table.addCell(valCell);
    }
}