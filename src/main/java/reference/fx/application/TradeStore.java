package reference.fx.application;

import reference.fx.domain.Trade;
import reference.fx.domain.TradeBooked;
import java.util.Optional;
import java.util.Objects;

/** Outbound port. Persist trade and outbox event in the same atomic operation. */
public interface TradeStore {
    record Booking(Trade trade, TradeBooked event) {
        public Booking {
            Objects.requireNonNull(trade);
            Objects.requireNonNull(event);
            if (!trade.id().equals(event.tradeId())) throw new IllegalArgumentException("Mismatched event");
        }
    }
    Optional<Booking> find(String key);
    /** Atomically insert or return the prior booking at this key. */
    Booking saveIfAbsent(String key, Booking booking);
}
