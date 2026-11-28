package com.pulsepass.organizationservice.unit.infrastructure.gateways.notificationservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.organizationservice.domain.exceptions.NotificationEventPublicationException;
import com.pulsepass.organizationservice.domain.gateways.notification.dtos.CreateNotificationEventInputDTO;
import com.pulsepass.organizationservice.domain.gateways.notification.dtos.NotificationEventTypeEnum;
import com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.NotificationGatewayImpl;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import tools.jackson.databind.json.JsonMapper;

class NotificationGatewayImplTest {

    private static final String EVENT_KEY = "11111111-1111-4111-8111-111111111111";
    private static final CreateNotificationEventInputDTO INPUT = new CreateNotificationEventInputDTO(
            EVENT_KEY,
            NotificationEventTypeEnum.ORGANIZER_REJECTED,
            "owner-person-key",
            "organization-key",
            "Maria Silva",
            "maria@exemplo.com.br",
            Map.of("recipient_name", "Maria Silva", "rejection_reason_description", "Inactive CNPJ")
    );

    private KafkaTemplate<String, String> kafkaTemplate;
    private NotificationGatewayImpl gateway;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        kafkaTemplate = mock(KafkaTemplate.class);
        gateway = new NotificationGatewayImpl(kafkaTemplate);
    }

    @AfterEach
    void tearDown() {
        Thread.interrupted();
    }

    @Test
    void createNotificationEvent_sendSucceeds_completesWithoutError() {
        when(kafkaTemplate.send(any(String.class), any(String.class), any(String.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        assertThatCode(() -> gateway.createNotificationEvent(INPUT)).doesNotThrowAnyException();
    }

    @Test
    void createNotificationEvent_sendSucceeds_publishesToTopicWithEventKeyAsKey() {
        when(kafkaTemplate.send(any(String.class), any(String.class), any(String.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        gateway.createNotificationEvent(INPUT);

        verify(kafkaTemplate).send(eq("notification_event"), eq(EVENT_KEY), any(String.class));
    }

    @Test
    void createNotificationEvent_sendSucceeds_publishesEnvelopeInSnakeCase() {
        when(kafkaTemplate.send(any(String.class), any(String.class), any(String.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        gateway.createNotificationEvent(INPUT);

        verify(kafkaTemplate).send(any(String.class), any(String.class), captor.capture());
        var json = JsonMapper.builder().build().readTree(captor.getValue());
        assertThat(json.get("event_type").asString()).isEqualTo("NOTIFICATION_EVENT_CREATION");
        assertThat(json.get("event_key").asString()).isEqualTo(EVENT_KEY);
        var data = json.get("event_data");
        assertThat(data.get("notification_event_key").asString()).isEqualTo(EVENT_KEY);
        assertThat(data.get("notification_event_type").asString()).isEqualTo("ORGANIZER_REJECTED");
        assertThat(data.get("person_key").asString()).isEqualTo("owner-person-key");
        assertThat(data.get("origin").asString()).isEqualTo("ORGANIZATION");
        assertThat(data.get("origin_key").asString()).isEqualTo("organization-key");
        assertThat(data.get("receiver_contact").get("name").asString()).isEqualTo("Maria Silva");
        assertThat(data.get("receiver_contact").get("email").asString()).isEqualTo("maria@exemplo.com.br");
        var variables = data.get("email").get("variables");
        assertThat(variables.get("recipient_name").asString()).isEqualTo("Maria Silva");
        assertThat(variables.get("rejection_reason_description").asString()).isEqualTo("Inactive CNPJ");
    }

    @Test
    void createNotificationEvent_executionFails_throwsNotificationEventPublicationException() {
        when(kafkaTemplate.send(any(String.class), any(String.class), any(String.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        assertThatThrownBy(() -> gateway.createNotificationEvent(INPUT))
                .isInstanceOf(NotificationEventPublicationException.class);
    }

    @Test
    void createNotificationEvent_sendThrows_throwsNotificationEventPublicationException() {
        when(kafkaTemplate.send(any(String.class), any(String.class), any(String.class)))
                .thenThrow(new IllegalStateException("metadata timeout"));

        assertThatThrownBy(() -> gateway.createNotificationEvent(INPUT))
                .isInstanceOf(NotificationEventPublicationException.class);
    }

    @Test
    void createNotificationEvent_interrupted_restoresInterruptFlagAndThrowsNotificationEventPublicationException() {
        when(kafkaTemplate.send(any(String.class), any(String.class), any(String.class)))
                .thenReturn(new InterruptedFuture());

        assertThatThrownBy(() -> gateway.createNotificationEvent(INPUT))
                .isInstanceOf(NotificationEventPublicationException.class);

        assertThat(Thread.currentThread().isInterrupted()).isTrue();
    }

    private static final class InterruptedFuture extends CompletableFuture<SendResult<String, String>> {

        @Override
        public SendResult<String, String> get() throws InterruptedException {
            throw new InterruptedException();
        }

        @Override
        public SendResult<String, String> get(long timeout, TimeUnit unit) throws InterruptedException {
            throw new InterruptedException();
        }
    }
}
