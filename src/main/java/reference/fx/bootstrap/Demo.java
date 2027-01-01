package reference.fx.bootstrap;

import reference.fx.application.BookingException;
import reference.fx.application.TradeBookingService;
import reference.fx.adapter.InMemoryTradeStore;
import reference.fx.adapter.DemoRiskCheck;
import reference.fx.domain.BookingRequest;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Map;

public final class Demo {
    public static void main(String[] args) {
        var store = new InMemoryTradeStore();
        var service = new TradeBookingService(store,
                new DemoRiskCheck(Map.of("EUR", new BigDecimal("1000000"))), Clock.systemUTC());
        var command = new BookingRequest("DEMO-1", "EUR", "USD", BookingRequest.Side.BUY,
                new BigDecimal("100000.00"), new BigDecimal("1.08"));
        var trade = service.book("demo-key-001", command);
        System.out.println("Booked: " + trade.id() + " | indicative USD value " + command.quoteAmount().toPlainString());
        System.out.println("Replay returns same trade: " + service.book("demo-key-001", command).id().equals(trade.id()));
        var trade1 = service.book("demo-key-002", command);
        System.out.println("Booked: " + trade1.id() + " | indicative USD value " + command.quoteAmount().toPlainString());
        System.out.println("Replay returns same trade: " + service.book("demo-key-002", command).id().equals(trade.id()));
        try {
            service.book("demo-key-002", new BookingRequest("DEMO-2", "AED", "USD", BookingRequest.Side.BUY,
                    new BigDecimal("1000000"), new BigDecimal("1.08")));
        } catch (BookingException e) {
            System.out.println("Over-limit booking: " + e.reason());
        }
        System.out.println("One outbox event recorded: " + (store.events().size() == 1));
    }
}
