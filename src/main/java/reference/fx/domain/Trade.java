package reference.fx.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Trade(UUID id, BookingRequest request, Instant bookedAt) {
    public Trade {
        Objects.requireNonNull(id);
        Objects.requireNonNull(request);
        Objects.requireNonNull(bookedAt);
    }
}
