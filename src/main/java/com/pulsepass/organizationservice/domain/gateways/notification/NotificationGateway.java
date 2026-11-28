package com.pulsepass.organizationservice.domain.gateways.notification;

import com.pulsepass.organizationservice.domain.gateways.notification.dtos.CreateNotificationEventInputDTO;

public interface NotificationGateway {

    void createNotificationEvent(CreateNotificationEventInputDTO input);
}
