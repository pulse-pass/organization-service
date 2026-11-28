package com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NotificationServiceCreateNotificationEventMessage(
        @JsonProperty("event_type") String eventType,
        @JsonProperty("event_key") String eventKey,
        @JsonProperty("event_data") NotificationServiceCreateNotificationEventData eventData
) {
}
