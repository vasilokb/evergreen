package aston.lab.limitserver.integration.kafka.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationChannel {
    EMAIL("email");

    private final String value;
}
