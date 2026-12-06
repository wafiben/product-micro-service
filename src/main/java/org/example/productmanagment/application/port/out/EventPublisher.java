package org.example.productmanagment.application.port.out;

import org.example.productmanagment.domain.events.ProductCreatedEvent;

import java.util.List;

public interface EventPublisher {
    void publish(ProductCreatedEvent event);

    List<ProductCreatedEvent> getPublished();
}