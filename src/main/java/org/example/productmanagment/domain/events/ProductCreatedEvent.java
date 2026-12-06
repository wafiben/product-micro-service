package org.example.productmanagment.domain.events;

public record ProductCreatedEvent(String eventId,
                                  String eventType,
                                  String createdAt,
                                  String productName,
                                  String categoryName) {
}
