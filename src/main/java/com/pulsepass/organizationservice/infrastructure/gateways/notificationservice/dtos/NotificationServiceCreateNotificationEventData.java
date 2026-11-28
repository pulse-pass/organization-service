package com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NotificationServiceCreateNotificationEventData(
        @JsonProperty("notification_event_key") String notificationEventKey,
        @JsonProperty("notification_event_type") String notificationEventType,
        @JsonProperty("person_key") String personKey,
        @JsonProperty("origin") String origin,
        @JsonProperty("origin_key") String originKey,
        @JsonProperty("receiver_contact") NotificationServiceCreateNotificationEventReceiverContact receiverContact,
        @JsonProperty("email") NotificationServiceCreateNotificationEventEmail email
) {
}
