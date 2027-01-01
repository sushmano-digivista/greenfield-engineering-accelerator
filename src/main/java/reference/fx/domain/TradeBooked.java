package reference.fx.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Minimal domain event; a real integration contract must be independently versioned. */
public record TradeBooked(UUID eventId, UUID tradeId, Instant occurredAt) {
    public TradeBooked {
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(tradeId);
        Objects.requireNonNull(occurredAt);
    }
}
