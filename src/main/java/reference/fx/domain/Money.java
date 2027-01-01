package reference.fx.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;
import java.util.Objects;

public record Money(String currency, BigDecimal amount) {

    public Money {
        Objects.requireNonNull(currency,"currency");
        Objects.requireNonNull(amount, "amount");
        currency = Currency.getInstance(currency.trim().toUpperCase(Locale.ROOT)).getCurrencyCode();
        amount = amount.stripTrailingZeros();
    }
}
