package th.ac.mahidol.rama.his.common.event;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable base class for all HIS domain events.
 * Domain events are published to RabbitMQ / Kafka for async inter-service communication.
 */
@Getter
public abstract class DomainEvent {

    private final String eventId;
    private final String eventType;
    private final Instant occurredAt;
    private final String sourceService;

    protected DomainEvent(String eventType, String sourceService) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.sourceService = sourceService;
        this.occurredAt = Instant.now();
    }
}
