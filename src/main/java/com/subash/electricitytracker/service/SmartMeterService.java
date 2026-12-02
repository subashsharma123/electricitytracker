package com.subash.electricitytracker.service;

import com.subash.electricitytracker.client.SmartMeterClient;
import com.subash.electricitytracker.model.SmartMeterProperties;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

@Service
public class SmartMeterService {

    private final SmartMeterClient client;
    private final SmartMeterProperties props;
    private final SnsClient snsClient;

    public SmartMeterService(SmartMeterClient client, SmartMeterProperties props) {
        this.client = client;
        this.props = props;
        this.snsClient = SnsClient.builder()
                .region(Region.US_EAST_1)
                .build();
    }

    public void generateAndSendDailyReport() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        LocalDate cycleStart = props.cycleStartDates().stream()
                .filter(d -> !d.isAfter(today))
                .max(Comparator.naturalOrder())
                .orElseThrow(() -> new IllegalStateException("No billing cycle date found before " + today));

        String token = client.authenticate();
        double totalKwh = client.fetchTotalUsageKwh(token, cycleStart, yesterday);

        long daysElapsed = Math.max(1, ChronoUnit.DAYS.between(cycleStart, today));
        double dailyAvg = totalKwh / daysElapsed;

        String subject = String.format("Electricity Usage: %.1f kWh used", totalKwh);
        String body = String.format(
                "Billing Cycle Start: %s%nUsage Through: %s (%d days)%nTotal Used: %.2f kWh%nDaily Average: %.2f kWh/day",
                cycleStart, yesterday, daysElapsed, totalKwh, dailyAvg
        );

        snsClient.publish(PublishRequest.builder()
                .topicArn(props.snsTopicArn())
                .subject(subject)
                .message(body)
                .build());
    }
}
