package com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record NotificationServiceCreateNotificationEventEmail(
        @JsonProperty("variables") Map<String, Object> variables
) {
}
