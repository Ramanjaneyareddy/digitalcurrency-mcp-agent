# Digital Currency Management Agent
### with MCP (Model Context Protocol) Integration

**Author:** **Ramanjaneya Reddy S**  
**Version:** 1.0.0  
**Stack:** Java 21 · Spring Boot 3.3.7 · Spring AI 1.0.0 · Azure OpenAI · MCP

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [System Architecture](#3-system-architecture)
4. [Component Design](#4-component-design)
5. [MCP Integration Design](#5-mcp-integration-design)
6. [Data Model](#6-data-model)
7. [API Reference](#7-api-reference)
8. [MCP Tools Reference](#8-mcp-tools-reference)
9. [Request Flow Diagrams](#9-request-flow-diagrams)
10. [Configuration Guide](#10-configuration-guide)
11. [Running the Project](#11-running-the-project)
12. [Connecting MCP Clients](#12-connecting-mcp-clients)
13. [Engineering Decisions & Problem Solving](#13-engineering-decisions--problem-solving)
14. [Future Roadmap](#14-future-roadmap)

---

## 1. Project Overview

This project is a **development-ready  AI Agent** built on Spring Boot that manages
digital currency data and delivers AI-powered investment intelligence via Azure OpenAI.

It was then extended with **MCP (Model Context Protocol)** — an open standard created
by Anthropic — to expose the agent's capabilities as a standardised, discoverable API
that any MCP-compatible AI client can connect to and use.

### What the system does

- Stores and manages digital currency data (price, market cap, timestamps) in a database
- Provides full CRUD REST API for currency management
- Delivers three AI-powered analysis features via Azure OpenAI GPT:
  - Investment analysis for individual currencies
  - Market trend predictions across the portfolio
  - Portfolio optimisation recommendations
- Exposes all AI capabilities as **MCP tools** — allowing Claude Desktop,
  other AI agents, and IDE plugins to call them programmatically

### Why MCP matters

Before MCP, each AI integration required custom code on both sides.
MCP standardises the contract:

```
Without MCP:  Agent A  <--custom code-->  Agent B  <--different custom code-->  Agent C
With MCP:     Agent A  <--MCP protocol-->  Agent B  <--MCP protocol-->           Agent C
```

This is the same shift REST made for web services — a common protocol
that every participant speaks, instead of bespoke integrations everywhere.

---

### Screenshots:
![Run_Locally](./screenshots/successful_run_console_logs.png)
![Postman](./screenshots/Postman_respons_Ai_Analisis_result_BTC.png)
![Postman](./screenshots/Postman_respons_Ai_market-predictions.png)
![Postman](./screenshots/Postman_respons_Ai_MCP_sse.png)
![Postman](./screenshots/Postman_respons_Get_All_Currencies.png)
![Postman](./screenshots/Postman_Response_MCP_Service_Info.png)


## 2. Technology Stack

| Layer | Technology | Version | Purpose |
|-------|-----------|---------|---------|
| Language | Java | 21 | Primary language |
| Framework | Spring Boot | 3.3.7 | Application framework |
| AI Framework | Spring AI | 1.0.0 | MCP server, tool registration |
| LLM Provider | Azure OpenAI (GPT) | SDK 1.0.0-beta.13 | AI analysis & predictions |
| HTTP Client | OkHttp (via azure-core-http-okhttp) | managed by BOM | Blocking HTTP, no Netty conflicts |
| Persistence | Spring Data JPA | managed by Boot | ORM and repository layer |
| Database | H2 (in-memory) | managed by Boot | Development database |
| Validation | Jakarta Validation | managed by Boot | Request validation |
| Build | Maven | 3.x | Build and dependency management |
| Protocol | MCP over SSE | 1.0.0 | AI tool interoperability |

### Key Dependency Design Decision — OkHttp over Netty

The Azure OpenAI SDK defaults to Netty for HTTP transport. Spring AI MCP Server
also uses Reactor-Netty. When both are on the classpath, they share a Netty event
loop registry across incompatible thread contexts (Spring MVC servlet threads vs
Reactor NIO threads), causing runtime failures.

**Solution:** Exclude `azure-core-http-netty` and use `azure-core-http-okhttp`
instead. OkHttp is purely blocking with no event loop — it works cleanly on any
thread, including Spring MVC's servlet threads.

---

## 3. System Architecture

### High-Level Architecture

```
+------------------------------------------------------------------+
|                    CLIENT LAYER                                  |
|                                                                  |
|  REST Clients          MCP Clients                               |
|  (Postman, browser,    (Claude Desktop, other Spring AI agents,  |
|   frontend apps)        IDE plugins like Cursor/VS Code)         |
+--------+-----------------------+----------------------------------+
         |                       |
         | HTTP REST             | MCP over SSE (HTTP)
         |                       |
+--------v-----------------------v----------------------------------+
|                    SPRING BOOT APPLICATION                       |
|                         (port 8080)                              |
|                                                                  |
|  +------------------+      +--------------------------------+    |
|  | REST Controllers |      |  MCP Server Layer              |    |
|  |                  |      |  (Spring AI MCP)               |    |
|  | /api/currencies  |      |  GET  /sse        (connect)    |    |
|  | /api/ai          |      |  POST /mcp/message (tool call) |    |
|  | /api/mcp/info    |      |  GET  /api/mcp/info            |    |
|  +--------+---------+      +---------------+----------------+    |
|           |                                |                     |
|           +--------------------------------+                     |
|                            |                                     |
|              +-------------v--------------+                      |
|              |      Service Layer         |                      |
|              |                            |                      |
|              |  DigitalCurrencyService    |                      |
|              |  AzureAiService            |                      |
|              |  CurrencyMcpTools          |                      |
|              +------+-----------+---------+                      |
|                     |           |                                |
|            +--------v---+   +---v-----------+                   |
|            | Repository |   | Azure OpenAI  |                   |
|            | (JPA)      |   | Client        |                   |
|            +--------+---+   | (OkHttp)      |                   |
|                     |       +---+-----------+                   |
|            +--------v---+       |                               |
|            | H2 Database|       | HTTPS                         |
|            | (in-memory)|       |                               |
|            +------------+   +---v---------------------------+   |
|                             | Azure OpenAI Service (cloud)  |   |
|                             | GPT deployment                |   |
|                             +-------------------------------+   |
+------------------------------------------------------------------+
```

### Package Structure

```
com.azure.digitalcurrency
|
+-- AzureAiCurrencyApplication.java     Spring Boot entry point
|
+-- config/
|   +-- DataInitializer.java            Seeds 5 sample currencies on startup
|
+-- model/
|   +-- DigitalCurrency.java            JPA entity (id, code, name, value, marketCap)
|
+-- repository/
|   +-- DigitalCurrencyRepository.java  JPA repository with custom queries
|
+-- service/
|   +-- DigitalCurrencyService.java     Business logic + orchestration
|   +-- AzureAiService.java             Azure OpenAI client wrapper
|
+-- controller/
|   +-- DigitalCurrencyController.java  CRUD REST endpoints (/api/currencies)
|   +-- AiAnalysisController.java       AI REST endpoints (/api/ai)
|   +-- McpInfoController.java          MCP info endpoint (/api/mcp/info)
|
+-- mcp/
    +-- CurrencyMcpTools.java           @Tool definitions — MCP tool implementations
    +-- McpServerConfig.java            Registers tools with Spring AI MCP server
```

---

## 4. Component Design

### 4.1 DigitalCurrency (Entity)

The core domain object, mapped to the `digital_currency` table.

| Field | Type | Constraints | Description |
|-------|------|------------|-------------|
| id | Long | PK, auto-generated | Internal identifier |
| currencyCode | String | Unique, not null | e.g. "BTC", "ETH" |
| currencyName | String | Not null | e.g. "Bitcoin" |
| currentValue | BigDecimal | Not null, positive, precision(25,2) | Price in USD |
| marketCap | BigDecimal | Not null, positive, precision(25,2) | Market cap in USD |
| createdAt | LocalDateTime | Auto on persist | Creation timestamp |
| updatedAt | LocalDateTime | Auto on update | Last update timestamp |

`BigDecimal` is used deliberately for monetary values — `double` and `float`
cannot represent decimal fractions exactly (IEEE 754 binary floating point),
which causes rounding errors in financial calculations.

### 4.2 DigitalCurrencyRepository

Extends `JpaRepository<DigitalCurrency, Long>` and adds:

```java
Optional<DigitalCurrency> findByCurrencyCode(String currencyCode);
List<DigitalCurrency> findByCurrencyNameContainingIgnoreCase(String name);

@Query("SELECT dc FROM DigitalCurrency dc ORDER BY dc.marketCap DESC")
List<DigitalCurrency> findAllOrderByMarketCapDesc();

@Query("SELECT dc FROM DigitalCurrency dc ORDER BY dc.currentValue DESC")
List<DigitalCurrency> findAllOrderByCurrentValueDesc();
```

Spring Data JPA generates the SQL implementation at runtime from method names
and JPQL annotations — no boilerplate SQL required.

### 4.3 AzureAiService

Wraps the Azure OpenAI SDK and provides three AI operations.
Each method follows the same pattern:

```
1. Build system message  (defines AI persona/role)
2. Build user prompt     (injects currency data from DB)
3. Call Azure OpenAI     (getChatCompletions with deployment name)
4. Extract response text (choices[0].message.content)
5. Return or handle error with descriptive message
```

**Key design choice — configurable deployment name:**
Azure OpenAI uses deployment names (set by the user in Azure Portal),
not model names. Making this a property (`azure.openai.deployment-name`)
avoids hardcoding and makes the service portable across Azure subscriptions.

### 4.4 DigitalCurrencyService

Orchestration layer between controllers/MCP tools and the repository/AI service.
Responsibilities:
- All repository access goes through this service (no direct repo calls from controllers)
- Constructs the data context passed to AI prompts
- Limits AI calls to top 5 currencies to control token usage

### 4.5 DataInitializer

Implements `CommandLineRunner` — seeds 5 currencies (BTC, ETH, ADA, DOT, SOL)
with realistic values on first startup if the table is empty. This means the
application is immediately usable after startup with no manual data entry.

---

## 5. MCP Integration Design

### 5.1 What is MCP?

Model Context Protocol (MCP) is an open standard created by Anthropic that
defines how AI agents expose capabilities (tools, resources, prompts) in a
structured, discoverable way.

Think of it as the REST standard for AI tool integration:
- REST standardised how systems expose data over HTTP
- MCP standardises how AI agents expose callable tools to LLMs

### 5.2 MCP Architecture in this project

This application acts as an **MCP Server**. It exposes tools that any
MCP Client (Claude Desktop, another Spring AI agent, IDE plugin) can
discover and call.

```
MCP Client                          MCP Server (this app)
    |                                       |
    |-- GET /sse --------------------------->|  (1) Establish SSE connection
    |<-- SSE stream opened ------------------|
    |                                       |
    |-- POST /mcp/message                   |
    |   { method: "tools/list" } ---------->|  (2) Discover available tools
    |<-- { tools: [...6 tools...] } ---------|
    |                                       |
    |-- POST /mcp/message                   |
    |   { method: "tools/call",             |
    |     name: "analyze_investment",       |
    |     arguments: {currencyCode:"BTC"}} ->|  (3) Call a tool
    |                                       |
    |                    CurrencyMcpTools.analyzeInvestment("BTC")
    |                           |
    |                    DigitalCurrencyService.getInvestmentAnalysis("BTC")
    |                           |
    |                    AzureAiService.analyzeInvestmentOpportunity(...)
    |                           |
    |                    Azure OpenAI API call (HTTPS)
    |                           |
    |<-- { content: "analysis text..." } ----|  (4) Return result
```

### 5.3 How @Tool registration works

Spring AI scans `CurrencyMcpTools` at startup and for each `@Tool` method:

1. Reads the method name, `@Tool(name=...)`, and `@Tool(description=...)`
2. Reads each parameter annotated with `@ToolParam(description=...)`
3. Uses Java reflection to generate a **JSON Schema** for the parameters
4. Registers the tool in the MCP server's tool registry

When a client calls `tools/list`, Spring AI returns all registered tools
with their names, descriptions, and parameter schemas — in a format the
LLM can understand and reason about to decide which tool to invoke.

### 5.4 Transport: SSE (Server-Sent Events)

MCP supports two transports. This project uses **SSE over HTTP**:

| Transport | Use case |
|-----------|---------|
| Stdio | Local process communication (e.g. CLI tools) |
| SSE | Network-based, microservice-friendly (used here) |

SSE was chosen because:
- Works over standard HTTP — no WebSocket upgrade needed
- Firewall/proxy friendly
- Suitable for microservice deployment
- Spring Boot's existing HTTP server handles it natively

### 5.5 McpServerConfig

The single configuration class that bridges `CurrencyMcpTools` into the
Spring AI MCP machinery:

```java
@Bean
public ToolCallbackProvider currencyToolCallbackProvider(CurrencyMcpTools tools) {
    return MethodToolCallbackProvider.builder()
            .toolObjects(tools)
            .build();
}
```

`MethodToolCallbackProvider` uses reflection to scan the passed object,
find all `@Tool` methods, and register them. This is the only wiring needed —
Spring AI handles everything else.

---

## 6. Data Model

### Entity Relationship

```
+---------------------------+
|     digital_currency      |
+---------------------------+
| id           BIGINT  PK   |
| currency_code VARCHAR(255) |  UNIQUE
| currency_name VARCHAR(255) |
| current_value DECIMAL(25,2)|
| market_cap    DECIMAL(25,2)|
| created_at    TIMESTAMP   |
| updated_at    TIMESTAMP   |
+---------------------------+
```

### Sample Data (seeded on startup)

| Code | Name | Value (USD) | Market Cap (USD) |
|------|------|------------|-----------------|
| BTC | Bitcoin | $45,000.00 | $850,000,000,000 |
| ETH | Ethereum | $3,200.00 | $385,000,000,000 |
| SOL | Solana | $180.00 | $55,000,000,000 |
| ADA | Cardano | $1.25 | $42,000,000,000 |
| DOT | Polkadot | $25.50 | $25,000,000,000 |

---

## 7. API Reference

### Currency CRUD Endpoints

| Method | URL | Description | Response |
|--------|-----|-------------|----------|
| GET | `/api/currencies` | List all currencies | 200 + array |
| GET | `/api/currencies/{id}` | Get by database ID | 200 / 404 |
| GET | `/api/currencies/code/{code}` | Get by currency code | 200 / 404 |
| GET | `/api/currencies/search?name=bit` | Search by name (case-insensitive) | 200 + array |
| GET | `/api/currencies/top-by-market-cap` | All currencies, sorted by market cap desc | 200 + array |
| GET | `/api/currencies/top-by-value` | All currencies, sorted by price desc | 200 + array |
| POST | `/api/currencies` | Create new currency | 201 / 400 |
| PUT | `/api/currencies/{id}` | Update existing currency | 200 / 404 |
| DELETE | `/api/currencies/{id}` | Delete currency | 204 / 404 |

**POST / PUT request body:**
```json
{
  "currencyCode": "BTC",
  "currencyName": "Bitcoin",
  "currentValue": 45000.00,
  "marketCap": 850000000000
}
```

### AI Analysis Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/ai/analysis/{currencyCode}` | AI investment analysis for one currency |
| GET | `/api/ai/market-predictions` | AI market trend predictions for all currencies |
| GET | `/api/ai/portfolio-optimization` | AI portfolio optimisation recommendations |

**Example response — /api/ai/analysis/BTC:**
```json
{
  "currencyCode": "BTC",
  "analysis": "Bitcoin (BTC) Analysis:\n\n1) Market Trends: Bitcoin continues to..."
}
```

### MCP Info Endpoint

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/mcp/info` | Returns MCP server details and tool list |

### MCP Protocol Endpoints (used by MCP clients automatically)

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/sse` | SSE connection endpoint for MCP clients |
| POST | `/mcp/message` | MCP JSON-RPC message handler |

---

## 8. MCP Tools Reference

All six tools are exposed via MCP and callable by any MCP client.

### analyze_investment
**Description:** Generates AI-powered investment analysis for a single currency.  
**Parameters:** `currencyCode` (string) — e.g. "BTC", "ETH", "SOL"  
**Returns:** JSON with `currencyCode` and `analysis` fields  
**AI content covers:** Market trends, risk assessment, investment recommendation, potential returns, time horizon

### predict_market_trends
**Description:** AI market trend predictions for all currencies in the database.  
**Parameters:** None  
**Returns:** JSON with `predictions` field  
**AI content covers:** Short-term (1-3 month) outlook, medium-term (3-12 month) outlook, price influencing factors, risk factors

### optimize_portfolio
**Description:** AI portfolio optimisation advice based on all tracked currencies.  
**Parameters:** None  
**Returns:** JSON with `optimization` field  
**AI content covers:** Asset allocation, diversification strategy, risk management, rebalancing frequency

### get_currency_data
**Description:** Retrieves raw stored data for a currency from the database.  
**Parameters:** `currencyCode` (string)  
**Returns:** JSON with code, name, currentValue, marketCap, updatedAt

### list_currencies
**Description:** Lists all tracked currencies ordered by market cap.  
**Parameters:** None  
**Returns:** JSON array of currencies with count

### compare_currencies
**Description:** Side-by-side AI comparison of two currencies.  
**Parameters:** `currencyCodeA` (string), `currencyCodeB` (string)  
**Returns:** JSON with both currency data objects and `aiComparison` analysis

---

## 9. Request Flow Diagrams

### Flow 1: Direct REST call — GET /api/ai/analysis/BTC

```
Client
  |
  | GET /api/ai/analysis/BTC
  v
AiAnalysisController.getInvestmentAnalysis("BTC")
  |
  v
DigitalCurrencyService.getInvestmentAnalysis("BTC")
  |
  +-- DigitalCurrencyRepository.findByCurrencyCode("BTC")
  |       |
  |       v
  |   H2 Database
  |       |
  |   Returns: DigitalCurrency{BTC, Bitcoin, 45000, 850B}
  |
  +-- AzureAiService.analyzeInvestmentOpportunity("BTC", "Bitcoin", 45000, 850B)
          |
          +-- Build ChatRequestMessages (system + user prompt with data)
          |
          +-- OpenAIClient.getChatCompletions(deploymentName, options)
                  |
                  | HTTPS POST (OkHttp blocking call)
                  v
              Azure OpenAI API
                  |
              Returns: ChatCompletions
                  |
          Extract choices[0].message.content
          |
  Return analysis string
  |
  v
ResponseEntity { "currencyCode": "BTC", "analysis": "..." }
  |
  v
Client receives JSON response
```

### Flow 2: MCP tool call — analyze_investment via Claude Desktop

```
Claude Desktop (MCP Client)
  |
  | User types: "Analyse Bitcoin from my database"
  | LLM decides: call analyze_investment tool
  |
  | POST /mcp/message
  | { "method": "tools/call",
  |   "params": { "name": "analyze_investment",
  |               "arguments": { "currencyCode": "BTC" } } }
  v
Spring AI MCP Server
  |
  +-- Looks up registered tool "analyze_investment"
  +-- Finds: CurrencyMcpTools.analyzeInvestment(String)
  +-- Calls: currencyMcpTools.analyzeInvestment("BTC")
  |
  v
CurrencyMcpTools.analyzeInvestment("BTC")
  |
  v
DigitalCurrencyService.getInvestmentAnalysis("BTC")
  | [same as Flow 1 from here]
  v
AzureAiService → Azure OpenAI API
  |
  v
Returns analysis JSON string
  |
  v
Spring AI MCP Server wraps result in MCP response format
  |
  v
Claude Desktop receives result
  |
  v
Claude presents analysis to user in natural language
```

---

## 10. Configuration Guide

All configuration is in `src/main/resources/application.properties`.

### Required — Azure OpenAI credentials

```properties
# Your Azure OpenAI resource endpoint (must end with /)
azure.openai.endpoint=https://YOUR-RESOURCE-NAME.openai.azure.com/

# API key from Azure Portal > Your OpenAI resource > Keys and Endpoint
azure.openai.api-key=YOUR_API_KEY_HERE

# The DEPLOYMENT NAME from Azure OpenAI Studio > Deployments
# This is the name YOU gave your deployment — NOT the model name
# e.g. if you named your deployment "gpt-35-turbo", use that exactly
azure.openai.deployment-name=YOUR_DEPLOYMENT_NAME
```

### How to find your deployment name

1. Go to https://oai.azure.com (Azure OpenAI Studio)
2. Select your resource
3. Click **Deployments** in the left menu
4. Copy the value in the **Deployment name** column (not the Model column)

### MCP Server configuration

```properties
spring.ai.mcp.server.enabled=true
spring.ai.mcp.server.name=digital-currency-agent
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.transport=SSE
```

### Database configuration (H2 — development)

```properties
spring.datasource.url=jdbc:h2:mem:digitalcurrency
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

Access the H2 console at http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:digitalcurrency` | Username: `sa` | Password: (empty)

---

## 11. Running the Project

### Prerequisites

- Java 21+
- Maven 3.6+
- Azure OpenAI resource with a deployed GPT model

### Steps

```bash
# 1. Clone or extract the project
cd cd digitalcurrency-mcp-agent

# 2. Set your Azure credentials in:
#    src/main/resources/application.properties

# 3. Build
mvn clean install

# 4. Run
mvn spring-boot:run
```

### Verify it is running

```bash
# Should return list of 5 seeded currencies
curl http://localhost:8080/api/currencies

# Should return AI market predictions
curl http://localhost:8080/api/ai/market-predictions

# Should return MCP server info and tool list
curl http://localhost:8080/api/mcp/info
```

---

## 12. Connecting MCP Clients

### Claude Desktop

Edit (or create) the Claude Desktop config file:

- **Mac:** `~/Library/Application Support/Claude/claude_desktop_config.json`
- **Windows:** `%APPDATA%\Claude\claude_desktop_config.json`

```json
{
  "mcpServers": {
    "digital-currency-agent": {
      "transport": "sse",
      "url": "http://localhost:8080/sse"
    }
  }
}
```

Restart Claude Desktop. A tools icon (🔧) will appear showing 6 available tools.

You can then ask Claude naturally:
- *"What are the market predictions for my currencies?"*
- *"Compare Bitcoin and Ethereum from my database"*
- *"Should I invest in Solana based on my data?"*

Claude will call the appropriate tool, get the response from your Spring Boot
agent, and present it conversationally.

### Another Spring AI Agent

Add this to the other agent's `application.yml`:

```yaml
spring:
  ai:
    mcp:
      client:
        enabled: true
        toolcallback:
          enabled: true
        sse:
          connections:
            digital-currency:
              url: http://localhost:8080
```

Spring AI will auto-discover and register all 6 tools for that agent's LLM.

---

## 13. Engineering Decisions & Problem Solving

Three real engineering challenges were solved during development:

### Problem 1 — Java type inference failure (compile error)

**Error:**
```
incompatible types: Map<String, Object & Serializable & Comparable<?>>
cannot be converted to Map<String, Object>
```

**Cause:** `Map.of()` with mixed value types (String + BigDecimal) causes Java's
type inference to produce an intersection type that is too narrow to assign to
`Map<String, Object>`.

**Solution:** Replace `Map.of()` with `new HashMap<>()` + explicit `put()` calls
wherever values of different types are mixed. `HashMap` has no type inference
at construction — it is always `HashMap<String, Object>`.

### Problem 2 — Netty event loop conflict (runtime error)

**Error:**
```
channel not registered to an event loop
```

**Cause:** The Azure OpenAI SDK uses Netty for HTTP transport by default.
The MCP server dependency (`spring-ai-starter-mcp-server-webmvc`) also
pulls Reactor-Netty onto the classpath. The two Netty environments share
a global event loop registry but run in incompatible thread contexts —
Spring MVC's servlet threads vs Reactor's NIO threads. The first call
succeeds by luck; subsequent calls from the wrong thread context fail.

**Solution:** Two-part fix:
1. Exclude `azure-core-http-netty` from the Azure AI dependency in `pom.xml`
2. Add `azure-core-http-okhttp` and configure the client explicitly:
   ```java
   .httpClient(new OkHttpAsyncHttpClientBuilder().build())
   ```
   OkHttp is purely blocking — no event loop, no thread context conflicts.

### Problem 3 — Azure OpenAI 500 error

**Error:**
```json
{ "code": 500, "message": "Internal Server Error" }
```

**Cause:** The code was passing `"gpt-3.5-turbo"` as the model identifier.
Azure OpenAI does not use OpenAI model names — it uses **deployment names**
defined by the user in Azure OpenAI Studio. Passing an unknown name results
in a 500 from Azure's API.

**Solution:**
1. Made the deployment name a configurable property: `azure.openai.deployment-name`
2. Added specific error messages per HTTP status code (401, 404, 500) to make
   future misconfiguration immediately diagnosable

---

## 14. Future Roadmap

### Short term
- **PostgreSQL** — replace H2 with a persistent database for production use
- **Real-time prices** — integrate CoinGecko or CoinMarketCap API to fetch
  live prices and auto-update the database on a schedule
- **Spring Security** — add API key authentication to protect endpoints

### Medium term
- **Streaming responses** — use Azure OpenAI streaming API so AI analysis
  streams back to the client token-by-token instead of waiting for the full response
- **Conversation memory** — use Spring AI's `ChatMemory` to maintain context
  across multiple questions in a session
- **Additional MCP tools** — `update_price`, `add_currency`, `set_price_alert`

### Long term
- **Multi-agent architecture** — connect this agent as a tool provider to a
  higher-level orchestrator agent that can combine currency data with news feeds,
  regulatory alerts, and macroeconomic indicators
- **MCP Resource exposure** — expose the currency database as MCP Resources
  (not just tools), allowing clients to subscribe to price change notifications

---

*Built with Spring Boot 3.3.7 · Spring AI 1.0.0 · Azure OpenAI · MCP*
