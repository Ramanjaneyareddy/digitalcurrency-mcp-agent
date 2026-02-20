package com.azure.digitalcurrency.controller;

import com.azure.digitalcurrency.service.DigitalCurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiAnalysisController {

    @Autowired
    private DigitalCurrencyService currencyService;

    @GetMapping("/analysis/{currencyCode}")
    public ResponseEntity<Map<String, String>> getInvestmentAnalysis(@PathVariable String currencyCode) {
        try {
            String analysis = currencyService.getInvestmentAnalysis(currencyCode.toUpperCase());
            Map<String, String> response = new HashMap<>();
            response.put("currencyCode", currencyCode.toUpperCase());
            response.put("analysis", analysis);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to generate investment analysis: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/market-predictions")
    public ResponseEntity<Map<String, String>> getMarketPredictions() {
        try {
            String predictions = currencyService.getMarketPredictions();
            Map<String, String> response = new HashMap<>();
            response.put("predictions", predictions);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to generate market predictions: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/portfolio-optimization")
    public ResponseEntity<Map<String, String>> getPortfolioOptimization() {
        try {
            String optimization = currencyService.getPortfolioOptimization();
            Map<String, String> response = new HashMap<>();
            response.put("optimization", optimization);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to generate portfolio optimization: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}