package com.shrysth.finsight.finance_ai_service.entities;

import com.shrysth.finsight.finance_ai_service.enums.TaxRegime;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "financial_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String reportTitle;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalIncome;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalExpenses;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal netSavings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaxRegime appliedTaxRegime;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal estimatedTaxLiability;

    @Column(columnDefinition = "TEXT")
    private String aiSummaryAndTips;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "pdf_bytes")
    private byte[] pdfBytes;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CategorizedTransaction> transactions = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public void addTransaction(CategorizedTransaction transaction) {
        transactions.add(transaction);
        transaction.setReport(this);
    }
}