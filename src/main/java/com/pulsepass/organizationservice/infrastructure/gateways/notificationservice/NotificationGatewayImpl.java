package com.pulsepass.organizationservice.infrastructure.gateways.notificationservice;

import com.pulsepass.organizationservice.common.JsonHandlers;
import com.pulsepass.organizationservice.domain.exceptions.NotificationEventPublicationException;
import com.pulsepass.organizationservice.domain.gateways.notification.NotificationGateway;
import com.pulsepass.organizationservice.domain.gateways.notification.dtos.CreateNotificationEventInputDTO;
import com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos.NotificationServiceCreateNotificationEventData;
import com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos.NotificationServiceCreateNotificationEventEmail;
import com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos.NotificationServiceCreateNotificationEventMessage;
import com.pulsepass.organizationservice.infrastructure.gateways.notificationservice.dtos.NotificationServiceCreateNotificationEventReceiverContact;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationGatewayImpl implements NotificationGateway {

    private static final Logger logger = LoggerFactory.getLogger(NotificationGatewayImpl.class);

    private static final String TOPIC = "notification_event";
    private static final String EVENT_TYPE = "NOTIFICATION_EVENT_CREATION";
    private static final String ORIGIN = "ORGANIZATION";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public NotificationGatewayImpl(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void createNotificationEvent(CreateNotificationEventInputDTO input) {
        logger.info(
                "NotificationGatewayImpl.createNotificationEvent - Publishing notification event {}",
                Map.of(
                        "notification_event_key", input.notificationEventKey(),
                        "notification_event_type", input.notificationEventType().name(),
                        "origin_key", input.originKey()
                )
        );

        String json = JsonHandlers.toJson(new NotificationServiceCreateNotificationEventMessage(
                EVENT_TYPE,
                input.notificationEventKey(),
                new NotificationServiceCreateNotificationEventData(
                        input.notificationEventKey(),
                        input.notificationEventType().name(),
                        input.personKey(),
                        ORIGIN,
                        input.originKey(),
                        new NotificationServiceCreateNotificationEventReceiverContact(
                                input.receiverName(),
                                input.receiverEmail()
                        ),
                        new NotificationServiceCreateNotificationEventEmail(input.emailVariables())
                )
        ));

        try {
            kafkaTemplate.send(TOPIC, input.notificationEventKey(), json).get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            logger.error(
                    "NotificationGatewayImpl.createNotificationEvent - Publication interrupted {}",
                    Map.of("notification_event_key", input.notificationEventKey()),
                    ex
            );
            throw new NotificationEventPublicationException();
        } catch (Exception ex) {
            logger.error(
                    "NotificationGatewayImpl.createNotificationEvent - Publication failed {}",
                    Map.of("notification_event_key", input.notificationEventKey()),
                    ex
            );
            throw new NotificationEventPublicationException();
        }
    }
}
