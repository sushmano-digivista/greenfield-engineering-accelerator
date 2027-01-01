package reference.fx.adapter;

import reference.fx.application.RiskCheck;
import reference.fx.domain.BookingRequest;
import java.math.BigDecimal;
import java.util.Map;

/** Synthetic per-trade base-currency limit; no cumulative exposure or reservation. */
public final class DemoRiskCheck implements RiskCheck {
    private final Map<String, BigDecimal> limits;

    public DemoRiskCheck(Map<String, BigDecimal> limits) {
        this.limits = Map.copyOf(limits);
    }

    @Override public boolean isEligible(BookingRequest request) {
        var limit = limits.get(request.baseCurrency());
        return limit != null && request.baseMoney().amount().compareTo(limit) <= 0;
    }
}
