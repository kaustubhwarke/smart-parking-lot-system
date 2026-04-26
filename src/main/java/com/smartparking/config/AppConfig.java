package com.smartparking.config;

import org.springframework.context.annotation.Configuration;

/**
 * Application-level configuration.
 * SpotAllocationStrategy is registered via @Component on NearestAvailableSpotStrategy.
 * To swap the algorithm, remove @Component from the current impl and add it to the new one.
 */
@Configuration
public class AppConfig {
}
