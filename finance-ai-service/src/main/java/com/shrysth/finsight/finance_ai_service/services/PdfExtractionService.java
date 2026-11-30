package com.shrysth.finsight.finance_ai_service.services;

import com.shrysth.finsight.finance_ai_service.exceptions.PdfProcessingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class PdfExtractionService {

    public String extractTextFromPdfs(List<MultipartFile> files, List<String> passwords) {
        if (files == null || files.isEmpty()) {
            throw new PdfProcessingException("At least one bank statement PDF must be uploaded.");
        }

        StringBuilder combinedText = new StringBuilder();

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            validatePdfFile(file);

            String password = (passwords != null && i < passwords.size() && passwords.get(i) != null)
                    ? passwords.get(i).trim()
                    : "";

            String extracted = extractSinglePdf(file, password);
            combinedText.append("\n--- STATEMENT ").append(i + 1)
                    .append(" (").append(file.getOriginalFilename()).append(") ---\n")
                    .append(extracted);
        }

        String finalResult = combinedText.toString().trim();
        if (finalResult.isEmpty()) {
            throw new PdfProcessingException("No readable text found in uploaded PDF(s). Scanned image-only PDFs are not supported.");
        }

        return finalResult;
    }

    private void validatePdfFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new PdfProcessingException("Uploaded file is empty.");
        }
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        boolean isPdfExtension = filename != null && filename.toLowerCase().endsWith(".pdf");
        boolean isPdfMime = "application/pdf".equalsIgnoreCase(contentType);

        if (!isPdfExtension && !isPdfMime) {
            throw new PdfProcessingException("Invalid file format for '" + filename + "'. Only PDF files are accepted.");
        }
    }

    private String extractSinglePdf(MultipartFile file, String password) {
        try (PDDocument document = Loader.loadPDF(file.getBytes(), password)) {
            PDFTextStripper stripper = new PDFTextStripper();
            // Sort by visual X/Y coordinates so multi-column bank tables stay aligned line-by-line
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        } catch (InvalidPasswordException e) {
            throw new PdfProcessingException(
                    "Incorrect or missing password for encrypted PDF: " + file.getOriginalFilename(), e);
        } catch (IOException e) {
            throw new PdfProcessingException(
                    "Failed to read PDF file: " + file.getOriginalFilename(), e);
        }
    }
}