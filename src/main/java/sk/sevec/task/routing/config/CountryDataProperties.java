package sk.sevec.task.routing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "countries")
public record CountryDataProperties(
        String url,
        Duration connectTimeout,
        Duration readTimeout
) {
}
