package com.babel.employee.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Exposes a {@link Clock} so time dependent logic is deterministic in tests.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock(@Value("${spring.jackson.time-zone:UTC}") String timeZone) {
        return Clock.system(ZoneId.of(timeZone));
    }
}
