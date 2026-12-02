package com.subash.electricitytracker.client;

import com.subash.electricitytracker.model.ApiDtos.*;
import com.subash.electricitytracker.model.SmartMeterProperties;
import com.subash.electricitytracker.model.User;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class SmartMeterClient {

    private static final DateTimeFormatter SMT_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private final RestClient restClient;
    private final User user;
    private final SmartMeterProperties props;

    public SmartMeterClient(User user, SmartMeterProperties props) {
        this.user = user;
        this.props = props;
        this.restClient = RestClient.builder()
                .baseUrl(props.baseUrl())
                .build();
    }

    public String authenticate() {
        AuthResponse response = restClient.post()
                .uri("/commonapi/user/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(user) // Serializes your User record directly!
                .retrieve()
                .body(AuthResponse.class);

        if (response == null || response.token() == null) {
            throw new IllegalStateException("Authentication failed: no token returned");
        }
        return response.token();
    }

    public double fetchTotalUsageKwh(String token, LocalDate startDate, LocalDate endDate) {
        DailyUsageRequest request = new DailyUsageRequest(
                props.esiid(),
                startDate.format(SMT_DATE_FMT),
                endDate.format(SMT_DATE_FMT)
        );

        DailyUsageResponse response = restClient.post()
                .uri("/api/usage/daily")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(DailyUsageResponse.class);

        if (response == null || response.dailyData() == null) {
            return 0.0;
        }

        return response.dailyData().stream()
                .mapToDouble(DailyReading::kwh)
                .sum();
    }
}
