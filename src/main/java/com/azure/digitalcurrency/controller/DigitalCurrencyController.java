package com.azure.digitalcurrency.controller;

import com.azure.digitalcurrency.model.DigitalCurrency;
import com.azure.digitalcurrency.service.DigitalCurrencyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/currencies")
@CrossOrigin(origins = "*")
public class DigitalCurrencyController {

    @Autowired
    private DigitalCurrencyService currencyService;

    @GetMapping
    public ResponseEntity<List<DigitalCurrency>> getAllCurrencies() {
        List<DigitalCurrency> currencies = currencyService.getAllCurrencies();
        return new ResponseEntity<>(currencies, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DigitalCurrency> getCurrencyById(@PathVariable Long id) {
        Optional<DigitalCurrency> currency = currencyService.getCurrencyById(id);
        return currency.map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<DigitalCurrency> getCurrencyByCode(@PathVariable String code) {
        Optional<DigitalCurrency> currency = currencyService.getCurrencyByCode(code);
        return currency.map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DigitalCurrency>> searchCurrencies(@RequestParam String name) {
        List<DigitalCurrency> currencies = currencyService.searchCurrenciesByName(name);
        return new ResponseEntity<>(currencies, HttpStatus.OK);
    }

    @GetMapping("/top-by-market-cap")
    public ResponseEntity<List<DigitalCurrency>> getTopByMarketCap() {
        List<DigitalCurrency> currencies = currencyService.getCurrenciesOrderedByMarketCap();
        return new ResponseEntity<>(currencies, HttpStatus.OK);
    }

    @GetMapping("/top-by-value")
    public ResponseEntity<List<DigitalCurrency>> getTopByValue() {
        List<DigitalCurrency> currencies = currencyService.getCurrenciesOrderedByValue();
        return new ResponseEntity<>(currencies, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<DigitalCurrency> createCurrency(@Valid @RequestBody DigitalCurrency currency) {
        try {
            DigitalCurrency savedCurrency = currencyService.createCurrency(currency);
            return new ResponseEntity<>(savedCurrency, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<DigitalCurrency> updateCurrency(@PathVariable Long id, 
                                                         @Valid @RequestBody DigitalCurrency currency) {
        try {
            DigitalCurrency updatedCurrency = currencyService.updateCurrency(id, currency);
            if (updatedCurrency != null) {
                return new ResponseEntity<>(updatedCurrency, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCurrency(@PathVariable Long id) {
        boolean deleted = currencyService.deleteCurrency(id);
        if (deleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}