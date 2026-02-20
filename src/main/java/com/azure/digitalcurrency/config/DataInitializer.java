package com.azure.digitalcurrency.config;

import com.azure.digitalcurrency.model.DigitalCurrency;
import com.azure.digitalcurrency.repository.DigitalCurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private DigitalCurrencyRepository repository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize sample digital currency data
        if (repository.count() == 0) {
            
            repository.save(new DigitalCurrency(
                "BTC", 
                "Bitcoin", 
                new BigDecimal("45000.00"), 
                new BigDecimal("850000000000")
            ));
            
            repository.save(new DigitalCurrency(
                "ETH", 
                "Ethereum", 
                new BigDecimal("3200.00"), 
                new BigDecimal("385000000000")
            ));
            
            repository.save(new DigitalCurrency(
                "ADA", 
                "Cardano", 
                new BigDecimal("1.25"), 
                new BigDecimal("42000000000")
            ));
            
            repository.save(new DigitalCurrency(
                "DOT", 
                "Polkadot", 
                new BigDecimal("25.50"), 
                new BigDecimal("25000000000")
            ));
            
            repository.save(new DigitalCurrency(
                "SOL", 
                "Solana", 
                new BigDecimal("180.00"), 
                new BigDecimal("55000000000")
            ));
            
            System.out.println("Sample digital currency data initialized successfully!");
        }
    }
}