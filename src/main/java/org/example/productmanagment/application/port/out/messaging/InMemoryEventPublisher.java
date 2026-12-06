package org.example.productmanagment.application.port.out.messaging;

import org.example.productmanagment.application.port.out.EventPublisher;
import org.example.productmanagment.domain.events.ProductCreatedEvent;

import java.util.ArrayList;
import java.util.List;

public class InMemoryEventPublisher implements EventPublisher {
    List<ProductCreatedEvent> events = new ArrayList<>();

    @Override
    public void publish(ProductCreatedEvent event) {
        events.add(event);
    }

    @Override
    public List<ProductCreatedEvent> getPublished() {
        return events;
    }

    public void clear() {
        events.clear();
    }
}
