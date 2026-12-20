package net.hmi.creditservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {
    public static final String CREATED = "credit.created";
    public static final String DECIDED = "credit.decided";

    @Bean NewTopic creditCreatedTopic() { return TopicBuilder.name(CREATED).partitions(3).replicas(1).build(); }
    @Bean NewTopic creditDecidedTopic() { return TopicBuilder.name(DECIDED).partitions(3).replicas(1).build(); }
}
