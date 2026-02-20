package com.azure.digitalcurrency.mcp;

import com.azure.digitalcurrency.model.DigitalCurrency;
import com.azure.digitalcurrency.service.AzureAiService;
import com.azure.digitalcurrency.service.DigitalCurrencyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ============================================================
 *  CurrencyMcpTools — MCP Tool Definitions
 * ============================================================
 *
 *  Each method annotated with @Tool becomes an MCP "tool" that
 *  any MCP client can discover and call.
 *
 *  HOW IT CONNECTS TO YOUR AGENT:
 *
 *  1. Spring AI MCP Server starts an SSE endpoint at /sse
 *  2. MCP client connects and asks "what tools do you have?"
 *  3. Server responds with the list of @Tool methods below
 *  4. MCP client (e.g. Claude Desktop, another agent) calls a tool
 *  5. Spring routes the call to the matching method here
 *  6. Method delegates to YOUR existing AzureAiService / DigitalCurrencyService
 *  7. Result is returned back to the MCP client as structured JSON
 *
 *  Your original code (AzureAiService, DigitalCurrencyService) is
 *  NOT modified at all — we just call it from here.
 * ============================================================
 */
@Component
public class CurrencyMcpTools {

    private final DigitalCurrencyService currencyService;
    private final AzureAiService azureAiService;
    private final ObjectMapper objectMapper;

    public CurrencyMcpTools(DigitalCurrencyService currencyService,
                            AzureAiService azureAiService,
                            ObjectMapper objectMapper) {
        this.currencyService = currencyService;
        this.azureAiService = azureAiService;
        this.objectMapper = objectMapper;
    }

    // ----------------------------------------------------------
    // TOOL 1: Get investment analysis for a specific currency
    //         (calls your existing AzureAiService under the hood)
    // ----------------------------------------------------------
    @Tool(
        name = "analyze_investment",
        description = """
            Generates an AI-powered investment analysis for a specific digital currency
            using Azure OpenAI. Returns analysis covering market trends, risk assessment,
            investment recommendation, potential returns, and time horizon.
            Use this when asked about whether to invest in a specific currency.
            """
    )
    public String analyzeInvestment(
            @ToolParam(description = "Currency code e.g. BTC, ETH, SOL, ADA, DOT") String currencyCode) {

        String analysis = currencyService.getInvestmentAnalysis(currencyCode.toUpperCase());

        // Use HashMap to avoid Java type inference issues with mixed-type Map.of()
        Map<String, Object> response = new HashMap<>();
        response.put("currencyCode", currencyCode.toUpperCase());
        response.put("analysis", analysis);
        return toJson(response);
    }

    // ----------------------------------------------------------
    // TOOL 2: Get market trend predictions for all currencies
    //         (calls your existing predictMarketTrends)
    // ----------------------------------------------------------
    @Tool(
        name = "predict_market_trends",
        description = """
            Generates AI-powered market trend predictions for the top digital currencies
            currently in the database. Returns short-term (1-3 month) and medium-term
            (3-12 month) outlooks, key price factors, and risk factors to watch.
            Use this for broad market overview questions.
            """
    )
    public String predictMarketTrends() {
        String predictions = currencyService.getMarketPredictions();

        Map<String, Object> response = new HashMap<>();
        response.put("predictions", predictions);
        return toJson(response);
    }

    // ----------------------------------------------------------
    // TOOL 3: Get portfolio optimization advice
    //         (calls your existing optimizePortfolio)
    // ----------------------------------------------------------
    @Tool(
        name = "optimize_portfolio",
        description = """
            Generates AI-powered portfolio optimization recommendations based on all
            currencies currently tracked in the database. Returns asset allocation
            suggestions, diversification strategies, risk management techniques,
            and recommended rebalancing frequency.
            Use this when asked about portfolio strategy or balancing investments.
            """
    )
    public String optimizePortfolio() {
        String optimization = currencyService.getPortfolioOptimization();

        Map<String, Object> response = new HashMap<>();
        response.put("optimization", optimization);
        return toJson(response);
    }

    // ----------------------------------------------------------
    // TOOL 4: Get current data for a specific currency from DB
    // ----------------------------------------------------------
    @Tool(
        name = "get_currency_data",
        description = """
            Retrieves the stored data for a specific digital currency from the database.
            Returns the currency code, name, current value (USD), market cap, and
            timestamps. Use this to get current stored price/market cap before analysis.
            """
    )
    public String getCurrencyData(
            @ToolParam(description = "Currency code e.g. BTC, ETH, SOL") String currencyCode) {

        Optional<DigitalCurrency> currency = currencyService.getCurrencyByCode(currencyCode.toUpperCase());

        if (currency.isPresent()) {
            DigitalCurrency c = currency.get();
            // HashMap avoids type inference issues when mixing String + BigDecimal values
            Map<String, Object> response = new HashMap<>();
            response.put("currencyCode", c.getCurrencyCode());
            response.put("currencyName", c.getCurrencyName());
            response.put("currentValue", c.getCurrentValue());
            response.put("marketCap", c.getMarketCap());
            response.put("updatedAt", c.getUpdatedAt() != null ? c.getUpdatedAt().toString() : "N/A");
            return toJson(response);
        } else {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Currency not found: " + currencyCode);
            return toJson(error);
        }
    }

    // ----------------------------------------------------------
    // TOOL 5: List all tracked currencies
    // ----------------------------------------------------------
    @Tool(
        name = "list_currencies",
        description = """
            Returns a list of all digital currencies currently tracked in the database,
            ordered by market cap (highest first). Includes code, name, value, and
            market cap for each. Use this to see what currencies are available.
            """
    )
    public String listCurrencies() {
        List<DigitalCurrency> currencies = currencyService.getCurrenciesOrderedByMarketCap();

        // Build each entry as HashMap<String, Object> — avoids intersection type inference error
        List<Map<String, Object>> items = new ArrayList<>();
        for (DigitalCurrency c : currencies) {
            Map<String, Object> item = new HashMap<>();
            item.put("code", c.getCurrencyCode());
            item.put("name", c.getCurrencyName());
            item.put("valueUsd", c.getCurrentValue());
            item.put("marketCap", c.getMarketCap());
            items.add(item);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("currencies", items);
        response.put("count", items.size());
        return toJson(response);
    }

    // ----------------------------------------------------------
    // TOOL 6: Compare two currencies side-by-side
    // ----------------------------------------------------------
    @Tool(
        name = "compare_currencies",
        description = """
            Compares two digital currencies side by side using stored data and generates
            an AI comparison analysis via Azure OpenAI. Returns data for both currencies
            plus an AI-generated comparative investment insight.
            Use this when asked to compare or choose between two currencies.
            """
    )
    public String compareCurrencies(
            @ToolParam(description = "First currency code e.g. BTC") String currencyCodeA,
            @ToolParam(description = "Second currency code e.g. ETH") String currencyCodeB) {

        Optional<DigitalCurrency> currencyA = currencyService.getCurrencyByCode(currencyCodeA.toUpperCase());
        Optional<DigitalCurrency> currencyB = currencyService.getCurrencyByCode(currencyCodeB.toUpperCase());

        if (currencyA.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Currency not found: " + currencyCodeA);
            return toJson(error);
        }
        if (currencyB.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Currency not found: " + currencyCodeB);
            return toJson(error);
        }

        DigitalCurrency a = currencyA.get();
        DigitalCurrency b = currencyB.get();

        // Build currency data maps using HashMap to avoid BigDecimal type inference issues
        Map<String, Object> dataA = new HashMap<>();
        dataA.put("code", a.getCurrencyCode());
        dataA.put("name", a.getCurrencyName());
        dataA.put("valueUsd", a.getCurrentValue());
        dataA.put("marketCap", a.getMarketCap());

        Map<String, Object> dataB = new HashMap<>();
        dataB.put("code", b.getCurrencyCode());
        dataB.put("name", b.getCurrencyName());
        dataB.put("valueUsd", b.getCurrentValue());
        dataB.put("marketCap", b.getMarketCap());

        // Delegate AI comparison to your existing AzureAiService
        String portfolioData = String.format(
            "%s (%s): $%s, Market Cap: $%s | %s (%s): $%s, Market Cap: $%s",
            a.getCurrencyName(), a.getCurrencyCode(), a.getCurrentValue(), a.getMarketCap(),
            b.getCurrencyName(), b.getCurrencyCode(), b.getCurrentValue(), b.getMarketCap()
        );
        String comparisonAnalysis = azureAiService.optimizePortfolio(
            "Compare these two currencies and recommend which is the better investment: " + portfolioData
        );

        Map<String, Object> response = new HashMap<>();
        response.put("currencyA", dataA);
        response.put("currencyB", dataB);
        response.put("aiComparison", comparisonAnalysis);
        return toJson(response);
    }

    // ----------------------------------------------------------
    // Helper — serialize any object to JSON string
    // ----------------------------------------------------------
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{\"error\": \"Failed to serialize response\"}";
        }
    }
}
