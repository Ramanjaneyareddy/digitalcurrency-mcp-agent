package com.azure.digitalcurrency.service;

import com.azure.digitalcurrency.model.DigitalCurrency;
import com.azure.digitalcurrency.repository.DigitalCurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class DigitalCurrencyService {

    @Autowired
    private DigitalCurrencyRepository repository;

    @Autowired
    private AzureAiService azureAiService;

    public List<DigitalCurrency> getAllCurrencies() {
        return repository.findAll();
    }

    public Optional<DigitalCurrency> getCurrencyById(Long id) {
        return repository.findById(id);
    }

    public Optional<DigitalCurrency> getCurrencyByCode(String code) {
        return repository.findByCurrencyCode(code);
    }

    public List<DigitalCurrency> searchCurrenciesByName(String name) {
        return repository.findByCurrencyNameContainingIgnoreCase(name);
    }

    public List<DigitalCurrency> getCurrenciesOrderedByMarketCap() {
        return repository.findAllOrderByMarketCapDesc();
    }

    public List<DigitalCurrency> getCurrenciesOrderedByValue() {
        return repository.findAllOrderByCurrentValueDesc();
    }

    public DigitalCurrency createCurrency(DigitalCurrency currency) {
        return repository.save(currency);
    }

    public DigitalCurrency updateCurrency(Long id, DigitalCurrency currencyDetails) {
        return repository.findById(id)
                .map(currency -> {
                    currency.setCurrencyCode(currencyDetails.getCurrencyCode());
                    currency.setCurrencyName(currencyDetails.getCurrencyName());
                    currency.setCurrentValue(currencyDetails.getCurrentValue());
                    currency.setMarketCap(currencyDetails.getMarketCap());
                    return repository.save(currency);
                })
                .orElse(null);
    }

    public boolean deleteCurrency(Long id) {
        return repository.findById(id)
                .map(currency -> {
                    repository.delete(currency);
                    return true;
                })
                .orElse(false);
    }

    public String getInvestmentAnalysis(String currencyCode) {
        return repository.findByCurrencyCode(currencyCode)
                .map(currency -> {
                    double currentValue = currency.getCurrentValue().doubleValue();
                    double marketCap = currency.getMarketCap().doubleValue();
                    return azureAiService.analyzeInvestmentOpportunity(
                        currency.getCurrencyCode(),
                        currency.getCurrencyName(),
                        currentValue,
                        marketCap
                    );
                })
                .orElse("Currency not found");
    }

    public String getMarketPredictions() {
        List<DigitalCurrency> currencies = repository.findAll();
        List<String> currencyNames = currencies.stream()
                .map(DigitalCurrency::getCurrencyName)
                .limit(5) // Limit to top 5 for analysis
                .toList();
        
        return azureAiService.predictMarketTrends(currencyNames);
    }

    public String getPortfolioOptimization() {
        List<DigitalCurrency> currencies = repository.findAll();
        StringBuilder portfolioData = new StringBuilder();
        
        currencies.forEach(currency -> {
            portfolioData.append(String.format(
                "%s (%s): $%.2f, Market Cap: $%.2f; ",
                currency.getCurrencyName(),
                currency.getCurrencyCode(),
                currency.getCurrentValue(),
                currency.getMarketCap()
            ));
        });
        
        return azureAiService.optimizePortfolio(portfolioData.toString());
    }
}