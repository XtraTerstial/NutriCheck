package com.nutricheck.controller;

import com.nutricheck.dto.AiAnalysisResponse;
import com.nutricheck.dto.ScanRequest;
import com.nutricheck.service.AiService;
import com.nutricheck.service.RateLimiterService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("/api/scan")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class ScanController {

    private final AiService aiService;
    private final RateLimiterService rateLimiterService;

    @PostMapping("/ingredients")
    public ResponseEntity<AiAnalysisResponse> analyzeIngredients(@RequestBody ScanRequest scanRequest, HttpServletRequest request) {
        String clientIp = extractClientIp(request);
        if (!rateLimiterService.isAllowed(clientIp)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded. Try again after 5 minutes.");
        }

        log.info("Analyzing ingredients for category: {}", scanRequest.getProductCategory());
        AiAnalysisResponse response = aiService.generateAiReply(scanRequest);
        return ResponseEntity.ok(response);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}