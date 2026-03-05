package com.naveenmandal.currencyapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConversionResult {
    private String from;
    private String to;
    private double amount;
    private double rate;

    private double convertedAmount;
    private String lastUpdated;
}
