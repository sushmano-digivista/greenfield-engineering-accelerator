package reference.fx.application;

import reference.fx.domain.BookingRequest;

/** Read-only preliminary eligibility check. Not a credit reservation or a real risk engine. */
public interface RiskCheck {
    boolean isEligible(BookingRequest request);
}
