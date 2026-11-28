package com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NotificationServiceCreateNotificationEventReceiverContact(
        @JsonProperty("name") String name,
        @JsonProperty("email") String email
) {
}
