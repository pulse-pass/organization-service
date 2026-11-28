package com.pulsepass.organizationservice.domain.gateways.notification.dtos;

import java.util.Map;

public record CreateNotificationEventInputDTO(
        String notificationEventKey,
        NotificationEventTypeEnum notificationEventType,
        String personKey,
        String originKey,
        String receiverName,
        String receiverEmail,
        Map<String, Object> emailVariables
) {
}
