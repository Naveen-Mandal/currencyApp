package com.naveenmandal.currencyapp.controller;// controller/CurrencyController.java
//package com.naveenmandal.currencyApp.controller;


import com.naveenmandal.currencyapp.model.ConversionResult;
import com.naveenmandal.currencyapp.model.ExchangeRateResponse;
import com.naveenmandal.currencyapp.service.CurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/currency")
public class CurrencyController {

    @Autowired
    private CurrencyService currencyService;

    // GET /api/currency/rates/USD
    @GetMapping("/rates/{currency}")
    public ResponseEntity<ExchangeRateResponse> getRates(@PathVariable String currency) {
        return ResponseEntity.ok(currencyService.getRates(currency));
    }

    // GET /api/currency/rates/USD/status
    @GetMapping("/rates/{currency}/status")
    public ResponseEntity<ExchangeRateResponse> getRatesWithStatus(@PathVariable String currency) {
        return ResponseEntity.ok(currencyService.getRatesWithStatus(currency));
    }

    // GET /api/currency/rate?from=USD&to=INR
    @GetMapping("/rate")
    public ResponseEntity<Double> getRate(
            @RequestParam String from,
            @RequestParam String to) {
        return ResponseEntity.ok(currencyService.getSpecificRate(from, to));
    }

    // GET /api/currency/convert?from=USD&to=INR&amount=100
    @GetMapping("/convert")
    public ResponseEntity<ConversionResult> convert(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double amount) {
        return ResponseEntity.ok(currencyService.convert(from, to, amount));
    }

    // GET /api/currency/safe/USD
    @GetMapping("/safe/{currency}")
    public ResponseEntity<ExchangeRateResponse> getRatesSafe(@PathVariable String currency) {
        return ResponseEntity.ok(currencyService.getRatesSafe(currency));
    }
}