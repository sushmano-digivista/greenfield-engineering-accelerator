package reference.fx.application;

import reference.fx.domain.BookingRequest;
import reference.fx.domain.Trade;
import reference.fx.domain.TradeBooked;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

public final class TradeBookingService implements BookTrade {
    private final TradeStore store;
    private final RiskCheck risk;
    private final Clock clock;

    public TradeBookingService(TradeStore store, RiskCheck risk, Clock clock) {
        this.store = Objects.requireNonNull(store);
        this.risk = Objects.requireNonNull(risk);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override public Trade book(String key, BookingRequest request) {
        if (key == null || !key.matches("[A-Za-z0-9_-]{8,80}")) {
            throw new IllegalArgumentException("Invalid demo idempotency key");
        }
        Objects.requireNonNull(request);
        var previous = store.find(key);
        if (previous.isPresent()) return verifyPayload(previous.get(), request);

        if (!risk.isEligible(request)) {
            throw new BookingException(BookingException.Reason.RISK_REJECTED);
        }
        var trade = new Trade(UUID.randomUUID(), request, clock.instant());
        var event = new TradeBooked(UUID.randomUUID(), trade.id(), trade.bookedAt());
        var committed = store.saveIfAbsent(key, new TradeStore.Booking(trade, event));
        return verifyPayload(committed, request);
    }

    private static Trade verifyPayload(TradeStore.Booking booking, BookingRequest request) {
        if (!booking.trade().request().equals(request)) {
            throw new BookingException(BookingException.Reason.IDEMPOTENCY_CONFLICT);
        }
        return booking.trade();
    }
}
