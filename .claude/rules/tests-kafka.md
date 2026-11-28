---
description: Kafka test helper: reading published messages and stopping the broker
paths:
  - "src/test/**"
---

# Tests with Kafka

- **ORG-268** `KafkaTools.retrieveMessages(topic, field, value)` reads what the service published: it creates a consumer with a random `group.id`, assigns the partitions of the topic, seeks to the beginning, reads up to the end offsets and keeps the messages whose JSON `field` equals `value`; it returns an empty list when the topic does not exist.
- **ORG-269** Because the service confirms the publication before answering (ORG-265), tests read the topic right after the response, with no sleeps or polling; an absent message is asserted as an empty list.
- **ORG-270** `KafkaTools.stopBroker()` and `startBroker()` run `docker stop` and `docker start` on the test Kafka container and wait for it to be `healthy`; a test that stops it calls `stopBroker()` inside the `try` whose `finally` restarts it.
- **ORG-271** `KafkaTools` follows the same pattern as `MockTools`: its only constants are the configurable bootstrap servers (`KAFKA_BOOTSTRAP_SERVERS`, default `localhost:9096`) and the test Kafka container name (`KAFKA_CONTAINER_NAME`, default `organization-service-test-kafka`), set by `BaseIntegrationTest`, and it has no topic- or message-specific methods: tests write the topic and the JSON path of the field inline in `retrieveMessages`, like the paths of `retrieveRequests`.
- **ORG-274** A Kafka gateway (`NotificationGatewayImpl`) is unit-tested with a mocked `KafkaTemplate<String, String>`, not against `StubHttpServer`, which is only for HTTP gateways (ORG-230): the tests check the topic and the record key (the `event_key`), the snake_case JSON envelope captured from the `send`, the `NotificationEventPublicationException` when the send future fails or the `send` throws, and, with a future whose `get()` throws `InterruptedException`, that the exception is thrown and the interrupt flag is restored (cleared in an `@AfterEach` with `Thread.interrupted()`).
