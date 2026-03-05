package com.naveenmandal.currencyapp.service;// service/CurrencyService.java

import com.naveenmandal.currencyapp.model.ConversionResult;
import com.naveenmandal.currencyapp.model.ExchangeRateResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;

import java.util.Map;

@Service
public class CurrencyService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${currency.api.base-url}")
    private String baseUrl;

    // ─────────────────────────────────────────
    // 1. getForObject — simplest, body only
    // ─────────────────────────────────────────
    public ExchangeRateResponse getRates(String currency) {
        String url = baseUrl + "/" + currency.toUpperCase();
        return restTemplate.getForObject(url, ExchangeRateResponse.class);
    }

    // ─────────────────────────────────────────
    // 2. getForEntity — body + status + headers
    // ─────────────────────────────────────────
    public ExchangeRateResponse getRatesWithStatus(String currency) {
        String url = baseUrl + "/" + currency.toUpperCase();

        ResponseEntity<ExchangeRateResponse> response =
                restTemplate.getForEntity(url, ExchangeRateResponse.class);

        System.out.println("Status      : " + response.getStatusCode());   // 200 OK
        System.out.println("Status value: " + response.getStatusCode()); // 200
        System.out.println("Has body    : " + response.hasBody());         // true
        System.out.println("Headers     : " + response.getHeaders());

        return response.getBody();
    }

    // ─────────────────────────────────────────
    // 3. exchange — custom headers + full control
    // ─────────────────────────────────────────
    public ExchangeRateResponse getRatesWithHeaders(String currency) {
        String url = baseUrl + "/" + currency.toUpperCase();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");
        headers.set("User-Agent", "CurrencyApp/1.0");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<ExchangeRateResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                ExchangeRateResponse.class
        );

        return response.getBody();
    }

    // ─────────────────────────────────────────
    // 4. exchange with URI variable placeholder
    // ─────────────────────────────────────────
    public ExchangeRateResponse getRatesWithUriVar(String currency) {
        String urlTemplate = baseUrl + "/{currency}";  // {currency} = placeholder

        ResponseEntity<ExchangeRateResponse> response = restTemplate.exchange(
                urlTemplate,
                HttpMethod.GET,
                null,
                ExchangeRateResponse.class,
                currency.toUpperCase()   // fills {currency}
        );

        return response.getBody();
    }

    // ─────────────────────────────────────────
    // 5. Get one specific rate  e.g. USD → INR
    // ─────────────────────────────────────────
    public double getSpecificRate(String from, String to) {
        ExchangeRateResponse response = getRates(from);

        Map<String, Double> rates = response.getRates();

        if (!rates.containsKey(to.toUpperCase())) {
            throw new RuntimeException("Currency not found: " + to.toUpperCase());
        }

        return rates.get(to.toUpperCase());
    }

    // ─────────────────────────────────────────
    // 6. Convert amount  e.g. 100 USD → INR
    // ─────────────────────────────────────────
    public ConversionResult convert(String from, String to, double amount) {
        ExchangeRateResponse response = getRates(from);

        if (response == null || response.getRates() == null) {
            throw new RuntimeException("Failed to fetch rates for: " + from);
        }

        Double rate = response.getRates().get(to.toUpperCase());

        if (rate == null) {
            throw new RuntimeException("Currency not found: " + to.toUpperCase());
        }

        double convertedAmount = Math.round(amount * rate * 100.0) / 100.0;

        return new ConversionResult(
                from.toUpperCase(),
                to.toUpperCase(),
                amount,
                rate,
                convertedAmount,
                response.getTimeLastUpdateUtc()   // "Tue, 03 Mar 2026 00:02:32 +0000"
        );
    }

    // ─────────────────────────────────────────
    // 7. Full error handling (production-safe)
    // ─────────────────────────────────────────
    public ExchangeRateResponse getRatesSafe(String currency) {
        String url = baseUrl + "/" + currency.toUpperCase();

        try {
            ResponseEntity<ExchangeRateResponse> response =
                    restTemplate.getForEntity(url, ExchangeRateResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.hasBody()) {
                ExchangeRateResponse body = response.getBody();

                // Also check API-level result field
                if (!"success".equals(body.getResult())) {
                    throw new RuntimeException("API returned non-success: " + body.getResult());
                }
                return body;
            }

            throw new RuntimeException("Unexpected status: " + response.getStatusCode());

        } catch (HttpClientErrorException e) {
            // 4xx — bad currency code, unauthorized, etc.
            throw new RuntimeException("Client error " + e.getStatusCode() + ": " + e.getResponseBodyAsString());

        } catch (HttpServerErrorException e) {
            // 5xx — API server issue
            throw new RuntimeException("Server error " + e.getStatusCode() + " from exchange API");

        } catch (ResourceAccessException e) {
            // Timeout or no internet
            throw new RuntimeException("Cannot reach API — check connection or timeout: " + e.getMessage());

        } catch (RestClientException e) {
            // Anything else
            throw new RuntimeException("Unexpected REST error: " + e.getMessage());
        }
    }
}