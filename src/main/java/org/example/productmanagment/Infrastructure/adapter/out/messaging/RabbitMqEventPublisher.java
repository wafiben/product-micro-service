package org.example.productmanagment.Infrastructure.adapter.out.messaging;

import org.example.productmanagment.Infrastructure.config.RabbitMQConfig;
import org.example.productmanagment.application.port.out.EventPublisher;
import org.example.productmanagment.domain.events.ProductCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RabbitMqEventPublisher implements EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMqEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public List<ProductCreatedEvent> getPublished() {
        return List.of();
    }


    public void publish(ProductCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PRODUCT_EXCHANGE,
                RabbitMQConfig.PRODUCT_CREATED_KEY,
                event
        );
    }
}
