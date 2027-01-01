package reference.fx.application;

public final class BookingException extends RuntimeException {
    public enum Reason { RISK_REJECTED, IDEMPOTENCY_CONFLICT }
    private final Reason reason;

    public BookingException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Reason reason() { return reason; }
}
