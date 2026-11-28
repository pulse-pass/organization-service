package com.pulsepass.organizationservice.common;

import io.restassured.path.json.JsonPath;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.PartitionInfo;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

public final class KafkaTools {

    private static String bootstrapServers = "localhost:9096";
    private static String containerName = "organization-service-test-kafka";

    private KafkaTools() {
    }

    private static String run(String... command) {
        try {
            Path outputFile = Files.createTempFile("kafka-tools", ".log");
            try {
                Process process = new ProcessBuilder(command)
                        .redirectErrorStream(true)
                        .redirectOutput(outputFile.toFile())
                        .start();
                boolean finished = process.waitFor(60, TimeUnit.SECONDS);
                if (!finished) {
                    process.destroyForcibly();
                }
                String output = Files.readString(outputFile).trim();
                if (!finished || process.exitValue() != 0) {
                    throw new IllegalStateException("Command failed: " + String.join(" ", command) + " " + output);
                }
                return output;
            } finally {
                Files.deleteIfExists(outputFile);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Command failed: " + String.join(" ", command), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Command interrupted: " + String.join(" ", command), e);
        }
    }

    public static void configure(String newBootstrapServers, String newContainerName) {
        bootstrapServers = newBootstrapServers;
        containerName = newContainerName;
    }

    public static List<JsonPath> retrieveMessages(String topic, String field, String value) {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, UUID.randomUUID().toString());
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        properties.put(ConsumerConfig.ALLOW_AUTO_CREATE_TOPICS_CONFIG, "false");

        List<JsonPath> messages = new ArrayList<>();
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(properties)) {
            List<PartitionInfo> partitionInfos = consumer.partitionsFor(topic, Duration.ofSeconds(10));
            if (partitionInfos == null || partitionInfos.isEmpty()) {
                return messages;
            }
            List<TopicPartition> partitions = partitionInfos.stream()
                    .map(info -> new TopicPartition(info.topic(), info.partition()))
                    .toList();
            consumer.assign(partitions);
            consumer.seekToBeginning(partitions);
            Map<TopicPartition, Long> endOffsets = consumer.endOffsets(partitions);
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
            while (partitions.stream()
                    .anyMatch(partition -> consumer.position(partition) < endOffsets.get(partition))) {
                if (System.nanoTime() > deadline) {
                    throw new IllegalStateException("Timed out reading the topic " + topic);
                }
                consumer.poll(Duration.ofMillis(500)).forEach(record -> {
                    JsonPath message = JsonPath.from(record.value());
                    if (value.equals(message.getString(field))) {
                        messages.add(message);
                    }
                });
            }
        }
        return messages;
    }

    public static void stopBroker() {
        run("docker", "stop", containerName);
    }

    public static void startBroker() {
        run("docker", "start", containerName);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(90);
        while (!"healthy".equals(run("docker", "inspect", "-f", "{{.State.Health.Status}}", containerName))) {
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("Kafka container did not become healthy");
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for Kafka", e);
            }
        }
    }
}
