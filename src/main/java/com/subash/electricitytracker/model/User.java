package com.subash.electricitytracker.model;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "user")
public record User(String username, String password, String isRememberMe) {}