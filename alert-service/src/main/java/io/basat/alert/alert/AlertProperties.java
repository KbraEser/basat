package io.basat.alert.alert;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.alert")
public record AlertProperties(Duration openAfter) {
}
