package com.esignflow.signature_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;


@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic signatureEventsTopic(
            @Value("${esignflow.kafka.topics.signature-events}") String topicName
    ){
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, String.valueOf(Duration.ofHours(24).toMillis()))
                .config(
                        TopicConfig.SEGMENT_MS_CONFIG,
                        String.valueOf(Duration.ofHours(1).toMillis())
                )
                .build();
    }
}
