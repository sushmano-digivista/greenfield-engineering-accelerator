package reference.fx.application;

import reference.fx.domain.BookingRequest;
import reference.fx.domain.Trade;

/** Inbound port. Callers do not know which adapter implements persistence or risk. */
public interface BookTrade {
    Trade book(String idempotencyKey, BookingRequest request);
}
