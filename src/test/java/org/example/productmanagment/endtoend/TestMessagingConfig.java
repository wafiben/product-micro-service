package org.example.productmanagment.endtoend;

import org.example.productmanagment.application.port.out.messaging.InMemoryEventPublisher;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestMessagingConfig {
    @Bean
    @Primary
    public InMemoryEventPublisher inMemoryEventPublisher() {
        return new InMemoryEventPublisher();
    }
}
