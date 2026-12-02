package com.subash.electricitytracker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ApiDtos {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AuthResponse(
        @JsonProperty("token") String token // Adjust key if /api/user/authenticate returns accessToken/jwt
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DailyUsageRequest(
        String esiid,
        String startDate, // MM/dd/yyyy
        String endDate
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DailyUsageResponse(
        @JsonProperty("dailyData") List<DailyReading> dailyData // Adjust key to match portal response array
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DailyReading(
        @JsonProperty("date") String date,
        @JsonProperty("reading") double kwh // Adjust key to match portal kWh field
    ) {}
}
