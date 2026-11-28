---
description: Kafka producer: gateway, envelope, timeout and failures
paths:
  - "**/domain/gateways/**"
  - "**/infrastructure/gateways/**"
  - "**/application/**"
  - "src/main/resources/application*.properties"
---

# Messaging

- **ORG-262** A message is published by a domain gateway (`NotificationGateway`) implemented with `KafkaTemplate<String, String>` in `infrastructure/gateways/<service>/`; the service never touches Kafka classes, and the flow publishes only after the `unitOfWork.commit()`.
- **ORG-263** A notification that is not critical (e.g. the owner e-mail after approving or rejecting) never changes the response: the service catches `Exception` around each step after the commit (the owner lookup; the building and publication of the event), logs it with `logger.error` and goes on, with no retry and no status change.
- **ORG-264** The value is the JSON envelope `{event_type, event_key, event_data}` of the consumer's contract, built from typed records with `@JsonProperty` in `infrastructure/gateways/<service>/dtos` and serialized with `JsonHandlers.toJson`; the record key is the `event_key` (here the `notification_event_key`, a new UUID per message).
- **ORG-265** The gateway calls `kafkaTemplate.send(topic, key, json).get()` so the publication is confirmed before the HTTP response; the wait is bounded by `spring.kafka.producer.properties.delivery.timeout.ms`, `max.block.ms` and `request.timeout.ms` in `application.properties` (5 s, 5 s, 3 s), never by a timeout on the `get()`.
- **ORG-266** `InterruptedException` interrupts the thread again (`Thread.currentThread().interrupt()`); it and any other failure of the send are logged in the gateway and become the domain exception of the operation (`NotificationEventPublicationException`, mapped to 422 like any gateway failure).
- **ORG-267** The origin of the messages (`ORGANIZATION`) and the topic name are constants of the gateway implementation; the service does not declare the topic (the consumer service does).
- **ORG-273** The API does not need Kafka to start or to answer: the producer connects lazily, so with the broker down only the publication fails (ORG-263). The `depends_on: kafka` of the `api` in the `test` compose (`condition: service_healthy`, `required: false`) only orders the startup, so the broker is usually ready when the first request arrives; `required: false` keeps the API starting even if Kafka is absent or unhealthy.
