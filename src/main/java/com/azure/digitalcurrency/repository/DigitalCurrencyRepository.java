package com.azure.digitalcurrency.repository;

import com.azure.digitalcurrency.model.DigitalCurrency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DigitalCurrencyRepository extends JpaRepository<DigitalCurrency, Long> {
    
    Optional<DigitalCurrency> findByCurrencyCode(String currencyCode);
    
    List<DigitalCurrency> findByCurrencyNameContainingIgnoreCase(String name);
    
    @Query("SELECT dc FROM DigitalCurrency dc ORDER BY dc.marketCap DESC")
    List<DigitalCurrency> findAllOrderByMarketCapDesc();
    
    @Query("SELECT dc FROM DigitalCurrency dc ORDER BY dc.currentValue DESC")
    List<DigitalCurrency> findAllOrderByCurrentValueDesc();
}