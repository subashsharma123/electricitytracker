package com.subash.electricitytracker.model;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.LocalDate;
import java.util.List;

@ConfigurationProperties(prefix = "smartmeter")
public record SmartMeterProperties(
    String baseUrl,
    String esiid,
    String meterNumber,
    String snsTopicArn,
    List<LocalDate> cycleStartDates
) {}
