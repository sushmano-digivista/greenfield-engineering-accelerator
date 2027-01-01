package reference.fx.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record ExchangeRate(CurrencyPair currencyPair, BigDecimal value) {
    public ExchangeRate {
        Objects.requireNonNull(currencyPair, "currencyPair");
        Objects.requireNonNull(value, "value");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Exchange rate must be positive!!");
        }
        value = value.stripTrailingZeros();
    }

    public Money convert(Money source) {
        Objects.requireNonNull(source, "source");
        if(!source.currency().equals(currencyPair.baseCurrency())) {
            throw new IllegalArgumentException("Source Currency doesnot match "+ "exchange rate base currency");
        }
        return new Money(currencyPair.quoteCurrency(), source.amount().multiply(value));
    }
}
