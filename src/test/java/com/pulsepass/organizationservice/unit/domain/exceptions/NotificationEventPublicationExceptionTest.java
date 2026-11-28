package com.pulsepass.organizationservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.organizationservice.domain.exceptions.DomainException;
import com.pulsepass.organizationservice.domain.exceptions.NotificationEventPublicationException;
import org.junit.jupiter.api.Test;

class NotificationEventPublicationExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new NotificationEventPublicationException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("ORG00009");
        assertThat(exception.getMessageKey()).isEqualTo("error.organization.notification_event_publication");
        assertThat(exception.getMessage()).isEqualTo("Notification event could not be published");
    }
}
