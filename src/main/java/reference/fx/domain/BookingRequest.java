package reference.fx.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Synthetic FX spot capture; base amount is positive; side is from the bank's
 * perspective.
 */
public record BookingRequest(String clientReference, CurrencyPair currencyPair,
        Side side, Money baseMoney, ExchangeRate exchangeRate) {
    public enum Side {
        BUY, SELL
    }

    public BookingRequest {
        clientReference = required(clientReference, "clientReference", 64);
        Objects.nonNull(currencyPair);
        Objects.requireNonNull(side, "side");
        Objects.requireNonNull(baseMoney, "money");
        Objects.requireNonNull(exchangeRate, "exchangeRate");
        if (!baseMoney.currency().equals(exchangeRate.currencyPair().baseCurrency()))
            throw new IllegalArgumentException("Trade currency and exchange rate " + "currency must match");        
        validatePositive(baseMoney.amount(), "baseAmount", 2);
        validatePositive(exchangeRate.value(), "rate", 8);
    }

    public BookingRequest(String clientReference, CurrencyPair currencyPair, Side side,
            BigDecimal baseAmount, BigDecimal rate) {
        this(clientReference, currencyPair, side, new Money(currencyPair.baseCurrency(), baseAmount), new ExchangeRate(currencyPair, rate));
    }

    public BookingRequest(String clientReference, String baseCurrency, String quoteCurrency, Side side,
            BigDecimal baseAmount, BigDecimal rate) {
        this(clientReference, new CurrencyPair(baseCurrency, quoteCurrency), side, baseAmount, rate);
    }


    public String baseCurrency() {
        return currencyPair.baseCurrency();
    }

    public String quoteCurrency() {
        return currencyPair.quoteCurrency();
    }

    private static BigDecimal validatePositive(BigDecimal value, String name, int scale) {
        if (value == null || value.signum() <= 0 || value.scale() > scale
                || value.precision() > 18 || value.compareTo(new BigDecimal("1000000000000")) > 0) {
            throw new IllegalArgumentException(name + " must be positive and within demo precision/scale limits");
        }
        return value.stripTrailingZeros();
    }

    private static String required(String value, String name, int max) {
        if (value == null || value.isBlank() || value.length() > max) {
            throw new IllegalArgumentException("Invalid " + name);
        }
        return value.trim();
    }
}
