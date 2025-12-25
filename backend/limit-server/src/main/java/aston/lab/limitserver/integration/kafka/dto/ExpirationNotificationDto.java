package aston.lab.limitserver.integration.kafka.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExpirationNotificationDto(
        String key, String recipient, String channel, ExpirationMessageDto body) {}
