package com.example.linkedInProject.ConnectionService.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic createConnectionRequestTopic(){
        return new NewTopic("connection_request_topic",3,(short)1);
    }

    @Bean
    public NewTopic createRequestAcceptedTopic(){
        return new NewTopic("request_accepted_topic",3,(short)1);
    }
}
