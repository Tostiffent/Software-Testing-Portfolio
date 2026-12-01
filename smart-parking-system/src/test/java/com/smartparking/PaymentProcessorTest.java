package com.smartparking;

import com.smartparking.model.PaymentMethod;
import com.smartparking.model.PaymentReceipt;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.ParkingLot;
import com.smartparking.service.PaymentProcessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** BVA on amount tendered + EP on payment method (R13). */
@DisplayName("M6 Payment - BVA and Equivalence Partitioning (R13)")
class PaymentProcessorTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 10, 10, 0);
    private final PaymentProcessor processor = new PaymentProcessor();

    /** A closed car ticket: 120 minutes -> fee Rs.80. */
    private static Ticket closedTicket(long minutes) {
        ParkingLot lot = new ParkingLot();
        lot.addSlot("C1", VehicleType.CAR);
        Ticket t = lot.park(new Vehicle("KA03XY7777", VehicleType.CAR), T0, false);
        return lot.exit(t.getId(), T0.plusMinutes(minutes));
    }

    // ---------- BVA on amount tendered (fee = 80) ----------

    @ParameterizedTest(name = "{0}: fee Rs.80, tendered Rs.{1} -> rejected")
    @CsvSource({
            "TC-PAY-01, -1, Amount cannot be negative",
            "TC-PAY-02, 0, Insufficient amount",
            "TC-PAY-03, 79, Insufficient amount",
    })
    void rejectedAmounts(String tcId, int amount, String expectedMessage) {
        Ticket ticket = closedTicket(120);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> processor.pay(ticket, amount, PaymentMethod.CASH), tcId);
        assertTrue(e.getMessage().startsWith(expectedMessage), e.getMessage());
        assertFalse(ticket.isPaid());
    }

    @ParameterizedTest(name = "{0}: fee Rs.80, tendered Rs.{1} -> paid, change Rs.{2}")
    @CsvSource({
            "TC-PAY-04, 80, 0",
            "TC-PAY-05, 81, 1",
    })
    void acceptedAmounts(String tcId, int amount, int expectedChange) {
        Ticket ticket = closedTicket(120);
        PaymentReceipt receipt = processor.pay(ticket, amount, PaymentMethod.CASH);
        assertEquals(expectedChange, receipt.getChange(), tcId);
        assertTrue(ticket.isPaid());
    }

    @Test
    @DisplayName("TC-PAY-06: fee Rs.0 (grace stay), tendered Rs.0 -> paid")
    void zeroFeeZeroAmount() {
        Ticket ticket = closedTicket(10);
        assertEquals(0, ticket.getFee());
        PaymentReceipt receipt = processor.pay(ticket, 0, PaymentMethod.CASH);
        assertEquals(0, receipt.getChange());
        assertTrue(ticket.isPaid());
    }

    // ---------- EP on payment method ----------

    @Test
    @DisplayName("TC-PAY-EP-01: CASH Rs.100 for Rs.80 -> change Rs.20")
    void cashWithChange() {
        PaymentReceipt receipt = processor.pay(closedTicket(120), 100, PaymentMethod.CASH);
        assertEquals(20, receipt.getChange());
    }

    @ParameterizedTest(name = "{0}: {1} exact Rs.80 -> paid")
    @CsvSource({"TC-PAY-EP-02, CARD", "TC-PAY-EP-03, UPI"})
    void digitalExactAmount(String tcId, PaymentMethod method) {
        Ticket ticket = closedTicket(120);
        PaymentReceipt receipt = processor.pay(ticket, 80, method);
        assertEquals(0, receipt.getChange(), tcId);
        assertTrue(ticket.isPaid());
    }

    @Test
    @DisplayName("TC-PAY-EP-04: CARD Rs.100 for Rs.80 -> rejected, exact amount required")
    void cardOverpayment() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> processor.pay(closedTicket(120), 100, PaymentMethod.CARD));
        assertEquals("Exact amount required for CARD payments", e.getMessage());
    }

    @Test
    @DisplayName("TC-PAY-EP-05: null payment method -> rejected")
    void nullMethod() {
        assertThrows(IllegalArgumentException.class, () -> processor.pay(closedTicket(120), 80, null));
    }
}
