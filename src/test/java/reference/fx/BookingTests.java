package reference.fx;

import reference.fx.domain.BookingRequest;
import reference.fx.domain.CurrencyPair;
import reference.fx.domain.ExchangeRate;
import reference.fx.domain.Money;
import reference.fx.application.BookingException;
import reference.fx.application.TradeBookingService;
import reference.fx.adapter.DemoRiskCheck;
import reference.fx.adapter.InMemoryTradeStore;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class BookingTests {
    private static int passed;
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), ZoneOffset.UTC);

    public static void main(String[] args) throws Exception {
        test("valid trade and exact decimal", () -> {
            var r = request("100.00", "1.08");
            check(r.exchangeRate().convert(r.baseMoney()).amount().compareTo(new BigDecimal("108.00")) == 0);
            var s = new InMemoryTradeStore();
            var t = service(s).book("test-key-01", r);
            check(t.bookedAt().equals(CLOCK.instant()) && s.events().size() == 1);
            check(s.events().getFirst().tradeId().equals(t.id()));
        });
        test("reject invalid amount, rate, and currency pair", () -> {
            expect(IllegalArgumentException.class, () -> request("0", "1.08"));
            expect(IllegalArgumentException.class, () -> request("100", "-1.08"));
            expect(IllegalArgumentException.class, () -> new BookingRequest("X", "EUR", "EUR", BookingRequest.Side.BUY,
                    BigDecimal.ONE, BigDecimal.ONE));
        });
        test("idempotent replay normalizes equivalent decimals", () -> {
            var s = new InMemoryTradeStore();
            var checks = new AtomicInteger();
            var b = new TradeBookingService(s, r -> {
                checks.incrementAndGet();
                return true;
            }, CLOCK);
            var one = b.book("test-key-02", request("100.00", "1.08"));
            var two = b.book("test-key-02", request("100", "1.0800"));
            check(one.equals(two) && s.events().size() == 1 && checks.get() == 1);
        });
        test("idempotency conflict", () -> {
            var s = new InMemoryTradeStore();
            var b = service(s);
            b.book("test-key-03", request("100", "1.08"));
            var ex = expect(BookingException.class, () -> b.book("test-key-03", request("101", "1.08")));
            check(ex.reason() == BookingException.Reason.IDEMPOTENCY_CONFLICT && s.events().size() == 1);
        });
        test("risk rejection does not write trade or event", () -> {
            var s = new InMemoryTradeStore();
            var ex = expect(BookingException.class, () -> service(s).book("test-key-04", request("1000001", "1.08")));
            check(ex.reason() == BookingException.Reason.RISK_REJECTED && s.events().isEmpty());
        });
        test("risk system error fails closed", () -> {
            var s = new InMemoryTradeStore();
            var b = new TradeBookingService(s, r -> {
                throw new IllegalStateException("unavailable");
            }, CLOCK);
            expect(IllegalStateException.class, () -> b.book("test-key-05", request("100", "1.08")));
            check(s.events().isEmpty());
        });
        test("concurrent replays persist one trade and one event", () -> {
            var s = new InMemoryTradeStore();
            var b = service(s);
            var cases = new ArrayList<Callable<UUID>>();
            for (int i = 0; i < 32; i++)
                cases.add(() -> b.book("test-key-06", request("100", "1.08")).id());
            try (var pool = Executors.newFixedThreadPool(8)) {
                var futures = pool.invokeAll(cases);
                var first = futures.getFirst().get();
                for (var f : futures)
                    check(f.get().equals(first));
                check(s.events().size() == 1);
            }
        });

        test("Currency Pair Validation and normalization check", () -> {
            var pair = new CurrencyPair("usd", "eur");
            check(pair.baseCurrency().equals("USD"));
            check(pair.quoteCurrency().equals("EUR"));
            check(pair.equals(new CurrencyPair("USD", "EUR")));
            expect(IllegalArgumentException.class, () -> new CurrencyPair("USD", "USD"));
            expect(IllegalArgumentException.class, () -> new CurrencyPair("EUR", "EUR"));
            expect(IllegalArgumentException.class, () -> new CurrencyPair("ABC", "USD"));
        });

        test("Booking Request uses Currency Pair", () -> {
            var pair = new CurrencyPair("eur", "usd");
            var request = new BookingRequest("DEMO-REF", pair, BookingRequest.Side.BUY, new BigDecimal("100"),
                    new BigDecimal("1.08"));
            check(request.currencyPair().equals(pair));
            check(pair.baseCurrency().equals("EUR"));
            check(pair.quoteCurrency().equals("USD"));
            check(request.equals(request("100", "1.08")));
        });

        test("Exchange Rate converts money correctly", () -> {
            var money = new Money("EUR", new BigDecimal("100000"));
            var rate = new ExchangeRate(new CurrencyPair("EUR", "USD"), new BigDecimal("1.08"));
            var result = rate.convert(money);
            check(result.currency().equals("USD"));
            check(result.amount().compareTo(new BigDecimal("108000")) == 0);
        });

        test("Invalid currency conversion is rejected", () -> {
            var money = new Money("GBP", new BigDecimal("100000"));
            var rate = new ExchangeRate(new CurrencyPair("EUR", "USD"), new BigDecimal("1.08"));

            expect(IllegalArgumentException.class, () -> rate.convert(money));
            expect(IllegalArgumentException.class,
                    () -> new ExchangeRate(new CurrencyPair("EUR", "USD"), BigDecimal.ZERO));

        });

        System.out.println("PASS: " + passed + " scenarios");
    }

    private static TradeBookingService service(InMemoryTradeStore store) {
        return new TradeBookingService(store, new DemoRiskCheck(Map.of("EUR", new BigDecimal("1000000"))), CLOCK);
    }

    private static BookingRequest request(String amount, String rate) {
        return new BookingRequest("DEMO-REF", "EUR", "USD", BookingRequest.Side.BUY,
                new BigDecimal(amount), new BigDecimal(rate));
    }

    private static void check(boolean condition) {
        if (!condition)
            throw new AssertionError("Check failed");
    }

    private static <T extends Throwable> T expect(Class<T> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable failure) {
            if (type.isInstance(failure))
                return type.cast(failure);
            throw new AssertionError("Expected " + type + " but got " + failure, failure);
        }
        throw new AssertionError("Expected " + type.getName());
    }

    private static void test(String name, Checked action) throws Exception {
        action.run();
        passed++;
        System.out.println("PASS: " + name);
    }

    @FunctionalInterface
    interface Checked {
        void run() throws Exception;
    }
}
