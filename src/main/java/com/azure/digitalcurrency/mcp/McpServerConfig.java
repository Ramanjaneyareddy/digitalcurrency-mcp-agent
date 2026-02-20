package com.azure.digitalcurrency.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ============================================================
 *  McpServerConfig — Registers @Tool methods with Spring AI
 * ============================================================
 *
 *  This bean tells Spring AI MCP Server which class contains
 *  the @Tool methods to expose via the MCP protocol.
 *
 *  When the MCP server starts, it scans CurrencyMcpTools and
 *  auto-generates the MCP "tools/list" response with proper
 *  JSON schemas for each @Tool method's parameters.
 *
 *  MCP clients connect to:
 *    SSE endpoint: GET  http://localhost:8080/sse
 *    Messages:     POST http://localhost:8080/mcp/message
 * ============================================================
 */
@Configuration
public class McpServerConfig {

    /**
     * Registers all @Tool-annotated methods in CurrencyMcpTools
     * as callable MCP tools.
     */
    @Bean
    public ToolCallbackProvider currencyToolCallbackProvider(CurrencyMcpTools currencyMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(currencyMcpTools)
                .build();
    }
}
