package com.reach.mock;

import com.reach.entity.Business;
import com.reach.entity.TaxRecord;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * MockInstitutionalApiService simulates the responses from:
 * - Rwanda Revenue Authority (RRA) — tax records and TIN verification
 * - Rwanda Development Board (RDB) — business registration data
 *
 * In production, these methods will be replaced with real HTTP calls
 * to the RRA and RDB APIs using Spring's RestTemplate or WebClient.
 */
@Service
public class MockInstitutionalApiService {

    // ─────────────────────────────────────────
    // MOCK RRA — TIN VERIFICATION
    // ─────────────────────────────────────────

    public boolean verifyTin(String tinNumber) {
        // Simulate: TINs starting with "0" are invalid
        return tinNumber != null && !tinNumber.startsWith("0") && tinNumber.length() == 9;
    }

    public Map<String, String> getTinDetails(String tinNumber) {
        // Simulate RRA TIN lookup response
        return Map.of(
                "tinNumber", tinNumber,
                "status", "ACTIVE",
                "registeredName", "Mock Business Ltd",
                "registrationDate", "2019-03-15"
        );
    }

    // ─────────────────────────────────────────
    // MOCK RRA — TAX RECORDS
    // ─────────────────────────────────────────

    public List<TaxRecord> getTaxRecords(String tinNumber, Business business) {
        // Simulate 3 years of tax history for any valid TIN
        TaxRecord year2023 = TaxRecord.builder()
                .business(business)
                .tinStatus("ACTIVE")
                .annualRevenue(new BigDecimal("12000000"))
                .taxPaid(new BigDecimal("1800000"))
                .estimatedProfit(new BigDecimal("6000000"))
                .filingConsistencyScore(90)
                .taxYear(2023)
                .build();

        TaxRecord year2022 = TaxRecord.builder()
                .business(business)
                .tinStatus("ACTIVE")
                .annualRevenue(new BigDecimal("9500000"))
                .taxPaid(new BigDecimal("1425000"))
                .estimatedProfit(new BigDecimal("4750000"))
                .filingConsistencyScore(85)
                .taxYear(2022)
                .build();

        TaxRecord year2021 = TaxRecord.builder()
                .business(business)
                .tinStatus("ACTIVE")
                .annualRevenue(new BigDecimal("7000000"))
                .taxPaid(new BigDecimal("1050000"))
                .estimatedProfit(new BigDecimal("3500000"))
                .filingConsistencyScore(80)
                .taxYear(2021)
                .build();

        return List.of(year2023, year2022, year2021);
    }

    // ─────────────────────────────────────────
    // MOCK RDB — BUSINESS REGISTRATION
    // ─────────────────────────────────────────

    public Map<String, String> getBusinessRegistration(String tinNumber) {
        // Simulate RDB business registration lookup
        return Map.of(
                "tinNumber", tinNumber,
                "businessName", "Mock Business Ltd",
                "registrationStatus", "ACTIVE",
                "sector", "Trade & Commerce",
                "complianceStatus", "COMPLIANT",
                "registrationDate", "2019-03-15",
                "district", "Kigali"
        );
    }

    public boolean isBusinessRegistered(String tinNumber) {
        // Simulate: all valid TINs are registered in RDB
        return verifyTin(tinNumber);
    }
}