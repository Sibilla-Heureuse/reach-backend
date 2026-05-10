package com.reach.controller;

import com.reach.dto.response.ApiResponse;
import com.reach.mock.MockInstitutionalApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * MockApiController
 *
 * Exposes the simulated RRA and RDB API responses as REST endpoints.
 * Used for frontend testing and MVP development only.
 * In production, these will be replaced by real RRA and RDB API calls
 * made internally from the backend — never exposed publicly.
 */
@RestController
@RequestMapping("/api/mock")
@RequiredArgsConstructor
public class MockApiController {

    private final MockInstitutionalApiService mockApiService;

    // ── RRA: Verify TIN ───────────────────────────────────
    @GetMapping("/rra/verify/{tin}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyTin(
            @PathVariable String tin) {

        boolean isValid = mockApiService.verifyTin(tin);

        if (!isValid) {
            return ResponseEntity.badRequest().body(ApiResponse.error(
                    "We could not verify your TIN. " +
                            "Please check your details or contact RRA."));
        }

        Map<String, String> details = mockApiService.getTinDetails(tin);
        return ResponseEntity.ok(ApiResponse.success(
                "TIN verified successfully",
                Map.of("verified", true, "details", details)));
    }

    // ── RRA: Get tax records for a TIN ────────────────────
    @GetMapping("/rra/tax-records/{tin}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTaxRecords(
            @PathVariable String tin) {

        if (!mockApiService.verifyTin(tin)) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("TIN not found in RRA records."));
        }

        Map<String, String> tinDetails = mockApiService.getTinDetails(tin);

        return ResponseEntity.ok(ApiResponse.success(
                "Tax records retrieved from RRA",
                Map.of(
                        "tin", tin,
                        "tinDetails", tinDetails,
                        "message", "3 years of tax history available"
                )));
    }

    // ── RDB: Get business registration ────────────────────
    @GetMapping("/rdb/business/{tin}")
    public ResponseEntity<ApiResponse<Map<String, String>>> getBusinessRegistration(
            @PathVariable String tin) {

        if (!mockApiService.isBusinessRegistered(tin)) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Business not found in RDB registry."));
        }

        Map<String, String> registrationData = mockApiService
                .getBusinessRegistration(tin);

        return ResponseEntity.ok(ApiResponse.success(
                "Business registration retrieved from RDB", registrationData));
    }

    // ── Health check ──────────────────────────────────────
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success(
                "Mock RRA and RDB APIs are running", "OK"));
    }
}