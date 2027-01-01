package reference.fx.domain;

import java.util.Currency;
import java.util.Locale;

public record CurrencyPair(String baseCurrency, String quoteCurrency) {

    public CurrencyPair {
        baseCurrency = normalize(baseCurrency);
        quoteCurrency = normalize(quoteCurrency);

        if (baseCurrency.equals(quoteCurrency))
            throw new IllegalArgumentException("Base Currency and Quote Currency should differ!!!");

    }

    private static String normalize(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Currency code is required!!");
        }
        return Currency.getInstance(code.trim().toUpperCase(Locale.ROOT)).getCurrencyCode();
    }

    @Override
    public String toString() {
        return baseCurrency + "/" + quoteCurrency;
    }

}