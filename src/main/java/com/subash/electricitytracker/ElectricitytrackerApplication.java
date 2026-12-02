package com.subash.electricitytracker;

import com.subash.electricitytracker.model.SmartMeterProperties;
import com.subash.electricitytracker.model.User;
import com.subash.electricitytracker.service.SmartMeterService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({User.class, SmartMeterProperties.class})
public class ElectricitytrackerApplication implements CommandLineRunner {

    private final SmartMeterService smartMeterService;

    public ElectricitytrackerApplication(SmartMeterService smartMeterService) {
        this.smartMeterService = smartMeterService;
    }

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(ElectricitytrackerApplication.class, args)));
    }

    @Override
    public void run(String... args) {
        smartMeterService.generateAndSendDailyReport();
    }
}
