package com.pulsepass.organizationservice.domain.exceptions;

public class NotificationEventPublicationException extends DomainException {

    public NotificationEventPublicationException() {
        super("Notification event could not be published");
    }

    @Override
    public String getCode() {
        return "ORG00009";
    }

    @Override
    public String getMessageKey() {
        return "error.organization.notification_event_publication";
    }
}
