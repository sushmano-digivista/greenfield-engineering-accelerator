package reference.fx.adapter;

import reference.fx.application.TradeStore;
import reference.fx.domain.TradeBooked;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Demo adapter only: one booking/event tuple per key; no durability across restarts. */
public final class InMemoryTradeStore implements TradeStore {
    private final ConcurrentMap<String, Booking> bookings = new ConcurrentHashMap<>();

    @Override public Optional<Booking> find(String key) {
        return Optional.ofNullable(bookings.get(key));
    }

    @Override public Booking saveIfAbsent(String key, Booking booking) {
        var previous = bookings.putIfAbsent(key, booking);
        return previous == null ? booking : previous;
    }

    public List<TradeBooked> events() {
        return bookings.values().stream().map(Booking::event).toList();
    }
}
