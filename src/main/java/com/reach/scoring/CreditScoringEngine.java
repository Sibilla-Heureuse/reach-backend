package com.reach.scoring;

import com.reach.entity.LoanApplication;
import com.reach.entity.ScoringResult;
import com.reach.entity.TaxRecord;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * CreditScoringEngine
 *
 * Primary factor: Verified RRA tax history
 * - Tax paid is a direct proxy for business profit and cash flow
 * - Rwanda tax is calculated as a percentage of business profits
 * - Therefore: higher consistent tax payments = higher repayment capacity
 *
 * Secondary factor: Loan purpose
 * - Productive purposes (equipment, stock, expansion) score higher
 * - Vague or non-productive purposes reduce the score
 */
@Component
public class CreditScoringEngine {

    // Tax rate assumption: ~15% corporate tax in Rwanda
    private static final BigDecimal TAX_RATE = new BigDecimal("0.15");

    // Maximum loan multiplier of estimated annual profit
    private static final BigDecimal MAX_LOAN_MULTIPLIER = new BigDecimal("2.5");

    // Repayment capacity: 30% of estimated monthly profit
    private static final BigDecimal REPAYMENT_CAPACITY_RATE = new BigDecimal("0.30");

    public ScoringResult calculate(LoanApplication application, List<TaxRecord> taxRecords) {

        // ── Step 1: Calculate average annual tax paid ──────────────
        BigDecimal totalTaxPaid = taxRecords.stream()
                .map(TaxRecord::getTaxPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgAnnualTaxPaid = totalTaxPaid
                .divide(new BigDecimal(taxRecords.size()), 2, RoundingMode.HALF_UP);

        // ── Step 2: Estimate net income from tax paid ──────────────
        // Net income = tax paid / tax rate
        // e.g. if business paid 1,800,000 RWF tax at 15% → profit = 12,000,000 RWF
        BigDecimal estimatedNetIncome = avgAnnualTaxPaid
                .divide(TAX_RATE, 2, RoundingMode.HALF_UP);

        // ── Step 3: Calculate repayment capacity (monthly) ─────────
        BigDecimal monthlyIncome = estimatedNetIncome
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        BigDecimal repaymentCapacity = monthlyIncome.multiply(REPAYMENT_CAPACITY_RATE);

        // ── Step 4: Calculate maximum eligible loan amount ─────────
        BigDecimal maximumEligibleAmount = estimatedNetIncome.multiply(MAX_LOAN_MULTIPLIER);

        // ── Step 5: Calculate filing consistency score ─────────────
        int avgConsistencyScore = (int) taxRecords.stream()
                .mapToInt(TaxRecord::getFilingConsistencyScore)
                .average()
                .orElse(0);

        // ── Step 6: Factor in loan purpose ─────────────────────────
        int purposeScore = evaluateLoanPurpose(application.getLoanPurpose());

        // ── Step 7: Final credit score (0-100) ─────────────────────
        // 70% weight on tax history consistency, 30% on loan purpose
        int creditScore = (int) ((avgConsistencyScore * 0.70) + (purposeScore * 0.30));

        // ── Step 8: Cap maximum loan at requested amount ───────────
        if (maximumEligibleAmount.compareTo(application.getRequestedAmount()) > 0) {
            maximumEligibleAmount = application.getRequestedAmount();
        }

        String notes = buildScoringNotes(
                estimatedNetIncome, avgConsistencyScore, purposeScore, creditScore);

        return ScoringResult.builder()
                .application(application)
                .estimatedNetIncome(estimatedNetIncome)
                .repaymentCapacity(repaymentCapacity)
                .maximumEligibleAmount(maximumEligibleAmount)
                .creditScore(creditScore)
                .scoringNotes(notes)
                .build();
    }

    private int evaluateLoanPurpose(String loanPurpose) {
        if (loanPurpose == null) return 50;

        String purpose = loanPurpose.toLowerCase();

        // Productive purposes — high score
        if (purpose.contains("equipment") || purpose.contains("machinery") ||
                purpose.contains("stock") || purpose.contains("inventory") ||
                purpose.contains("expansion") || purpose.contains("hire") ||
                purpose.contains("employees") || purpose.contains("production")) {
            return 90;
        }

        // Growth purposes — medium-high score
        if (purpose.contains("marketing") || purpose.contains("renovation") ||
                purpose.contains("technology") || purpose.contains("software") ||
                purpose.contains("training") || purpose.contains("export")) {
            return 75;
        }

        // Working capital — medium score
        if (purpose.contains("working capital") || purpose.contains("cash flow") ||
                purpose.contains("operations") || purpose.contains("supplies")) {
            return 60;
        }

        // Vague or unclear — lower score
        return 40;
    }

    private String buildScoringNotes(BigDecimal netIncome, int consistencyScore,
                                     int purposeScore, int creditScore) {
        return String.format(
                "Estimated net income: %s RWF | " +
                        "Filing consistency: %d/100 | " +
                        "Loan purpose score: %d/100 | " +
                        "Final credit score: %d/100",
                netIncome.toPlainString(),
                consistencyScore,
                purposeScore,
                creditScore
        );
    }
}