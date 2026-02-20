package com.azure.digitalcurrency.service;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.*;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.http.okhttp.OkHttpAsyncHttpClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AzureAiService {

    private static final Logger log = LoggerFactory.getLogger(AzureAiService.class);

    private final OpenAIClient client;

    /*
     * IMPORTANT — Azure OpenAI uses DEPLOYMENT NAMES, not model names.
     *
     * In Azure Portal → OpenAI Studio → Deployments, you create a deployment
     * and give it a name like "gpt-35-turbo" or "my-gpt4".
     * That deployment name is what goes in getChatCompletions(...).
     *
     * Set it in application.properties:
     *   azure.openai.deployment-name=YOUR_DEPLOYMENT_NAME
     */
    private final String deploymentName;

    public AzureAiService(
            @Value("${azure.openai.endpoint}") String endpoint,
            @Value("${azure.openai.api-key}") String apiKey,
            @Value("${azure.openai.deployment-name}") String deploymentName) {

        this.deploymentName = deploymentName;

        log.info("Initialising AzureAiService — endpoint: {}, deployment: {}", endpoint, deploymentName);

        this.client = new OpenAIClientBuilder()
                .endpoint(endpoint)
                .credential(new AzureKeyCredential(apiKey))
                .httpClient(new OkHttpAsyncHttpClientBuilder().build())
                .buildClient();
    }

    /**
     * Generate investment analysis for a digital currency using Azure OpenAI
     */
    public String analyzeInvestmentOpportunity(String currencyCode, String currencyName,
                                               double currentValue, double marketCap) {
        try {
            log.debug("analyzeInvestmentOpportunity — code={}, deployment={}", currencyCode, deploymentName);

            List<ChatRequestMessage> chatMessages = new ArrayList<>();
            chatMessages.add(new ChatRequestSystemMessage(
                "You are a financial analyst specialising in digital currencies and investments. " +
                "Provide detailed investment analysis based on the given currency data."
            ));

            String userPrompt = String.format(
                "Analyse the investment potential of %s (%s). " +
                "Current value: $%.2f, Market cap: $%.2f. " +
                "Provide analysis on: 1) Market trends, 2) Risk assessment, " +
                "3) Investment recommendation, 4) Potential returns, 5) Time horizon considerations.",
                currencyName, currencyCode, currentValue, marketCap
            );

            chatMessages.add(new ChatRequestUserMessage(userPrompt));

            ChatCompletionsOptions options = new ChatCompletionsOptions(chatMessages);
            options.setMaxTokens(500);
            options.setTemperature(0.7);

            ChatCompletions result = client.getChatCompletions(deploymentName, options);

            if (result.getChoices() != null && !result.getChoices().isEmpty()) {
                return result.getChoices().get(0).getMessage().getContent();
            }
            return "Unable to generate investment analysis at this time.";

        } catch (Exception e) {
            log.error("analyzeInvestmentOpportunity failed — deployment={}, error={}", deploymentName, e.getMessage(), e);
            return buildErrorMessage("investment analysis", e);
        }
    }

    /**
     * Generate market prediction for digital currencies
     */
    public String predictMarketTrends(List<String> currencies) {
        try {
            log.debug("predictMarketTrends — currencies={}, deployment={}", currencies, deploymentName);

            List<ChatRequestMessage> chatMessages = new ArrayList<>();
            chatMessages.add(new ChatRequestSystemMessage(
                "You are a cryptocurrency market analyst. Provide market trend predictions " +
                "based on current market conditions and technical analysis."
            ));

            String currencyList = String.join(", ", currencies);
            String userPrompt = String.format(
                "Provide market trend predictions for the following digital currencies: %s. " +
                "Include: 1) Short-term outlook (1-3 months), 2) Medium-term outlook (3-12 months), " +
                "3) Key factors influencing prices, 4) Risk factors to watch.",
                currencyList
            );

            chatMessages.add(new ChatRequestUserMessage(userPrompt));

            ChatCompletionsOptions options = new ChatCompletionsOptions(chatMessages);
            options.setMaxTokens(600);
            options.setTemperature(0.6);

            ChatCompletions result = client.getChatCompletions(deploymentName, options);

            if (result.getChoices() != null && !result.getChoices().isEmpty()) {
                return result.getChoices().get(0).getMessage().getContent();
            }
            return "Unable to generate market predictions at this time.";

        } catch (Exception e) {
            log.error("predictMarketTrends failed — deployment={}, error={}", deploymentName, e.getMessage(), e);
            return buildErrorMessage("market predictions", e);
        }
    }

    /**
     * Generate portfolio optimisation recommendations
     */
    public String optimizePortfolio(String portfolioData) {
        try {
            log.debug("optimizePortfolio — deployment={}", deploymentName);

            List<ChatRequestMessage> chatMessages = new ArrayList<>();
            chatMessages.add(new ChatRequestSystemMessage(
                "You are a portfolio optimisation specialist for digital currencies. " +
                "Provide detailed recommendations for portfolio balance and risk management."
            ));

            String userPrompt = String.format(
                "Based on the following portfolio data: %s. " +
                "Provide optimisation recommendations including: 1) Asset allocation suggestions, " +
                "2) Diversification strategies, 3) Risk management techniques, 4) Rebalancing frequency.",
                portfolioData
            );

            chatMessages.add(new ChatRequestUserMessage(userPrompt));

            ChatCompletionsOptions options = new ChatCompletionsOptions(chatMessages);
            options.setMaxTokens(500);
            options.setTemperature(0.5);

            ChatCompletions result = client.getChatCompletions(deploymentName, options);

            if (result.getChoices() != null && !result.getChoices().isEmpty()) {
                return result.getChoices().get(0).getMessage().getContent();
            }
            return "Unable to generate portfolio optimisation at this time.";

        } catch (Exception e) {
            log.error("optimizePortfolio failed — deployment={}, error={}", deploymentName, e.getMessage(), e);
            return buildErrorMessage("portfolio optimisation", e);
        }
    }

    // ------------------------------------------------------------------
    // Builds a user-friendly error message that includes the HTTP status
    // code when available, making it easier to diagnose issues.
    // ------------------------------------------------------------------
    private String buildErrorMessage(String operation, Exception e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("Status code 404")) {
            return String.format(
                "Error in %s: Deployment '%s' not found (404). " +
                "Check azure.openai.deployment-name in application.properties matches " +
                "the exact deployment name in your Azure OpenAI Studio.",
                operation, deploymentName
            );
        }
        if (msg != null && msg.contains("Status code 401")) {
            return String.format(
                "Error in %s: Authentication failed (401). " +
                "Check azure.openai.api-key in application.properties.",
                operation
            );
        }
        if (msg != null && msg.contains("Status code 500")) {
            return String.format(
                "Error in %s: Azure OpenAI returned 500. " +
                "Possible causes: deployment '%s' is still provisioning, " +
                "or the model version is not supported in your region. " +
                "Check Azure Portal → OpenAI Studio → Deployments.",
                operation, deploymentName
            );
        }
        return String.format("Error generating %s: %s", operation, msg);
    }
}
