package com.azure.digitalcurrency.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * ============================================================
 *  McpInfoController
 * ============================================================
 *  Convenience endpoint that shows MCP connection details and
 *  the list of tools exposed by this agent.
 *
 *  GET http://localhost:8080/api/mcp/info
 * ============================================================
 */
@RestController
@RequestMapping("/api/mcp")
@CrossOrigin(origins = "*")
public class McpInfoController {

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getMcpInfo() {
        return ResponseEntity.ok(Map.of(
            "mcpServer", Map.of(
                "name",        "digital-currency-agent",
                "version",     "1.0.0",
                "transport",   "SSE (Server-Sent Events)",
                "sseEndpoint", "http://localhost:8080/sse",
                "msgEndpoint", "http://localhost:8080/mcp/message"
            ),
            "exposedTools", List.of(
                Map.of(
                    "name",        "analyze_investment",
                    "description", "AI investment analysis for a specific currency (BTC, ETH, etc.)",
                    "parameters",  List.of("currencyCode: string")
                ),
                Map.of(
                    "name",        "predict_market_trends",
                    "description", "AI market trend predictions for all tracked currencies",
                    "parameters",  List.of()
                ),
                Map.of(
                    "name",        "optimize_portfolio",
                    "description", "AI portfolio optimization recommendations",
                    "parameters",  List.of()
                ),
                Map.of(
                    "name",        "get_currency_data",
                    "description", "Get stored price/market cap for a currency from the database",
                    "parameters",  List.of("currencyCode: string")
                ),
                Map.of(
                    "name",        "list_currencies",
                    "description", "List all tracked currencies ordered by market cap",
                    "parameters",  List.of()
                ),
                Map.of(
                    "name",        "compare_currencies",
                    "description", "Side-by-side AI comparison of two currencies",
                    "parameters",  List.of("currencyCodeA: string", "currencyCodeB: string")
                )
            ),
            "howToConnect", Map.of(
                "claudeDesktop", "Add this server to claude_desktop_config.json (see README.md)",
                "otherAgents",   "Point your MCP client's SSE URL to http://localhost:8080/sse"
            )
        ));
    }
}
