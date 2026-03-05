package com.naveenmandal.currencyapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data  //not using @AllArgsConstructor and @NoArgsConstructor because we want to use the builder pattern for this class
// not using @Entity because this class is not going to be stored in the database, it's just a response object that we will return to the client
public class ExchangeRateResponse {
    @JsonProperty("time_last_update_utc")
    private String timeLastUpdateUtc;

    @JsonProperty("result")
    private String result;

    @JsonProperty("base_code")
    private String baseCode;

    @JsonProperty("rates")
    private Map<String, Double> rates;
}
