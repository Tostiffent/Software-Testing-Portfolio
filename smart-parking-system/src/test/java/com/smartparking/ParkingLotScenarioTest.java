package com.smartparking;

import com.smartparking.model.PaymentMethod;
import com.smartparking.model.PaymentReceipt;
import com.smartparking.model.Reservation;
import com.smartparking.model.SlotState;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.ParkingFullException;
import com.smartparking.service.ParkingLot;
import com.smartparking.service.PaymentProcessor;
import com.smartparking.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Use-case / scenario tests of the entry, exit and payment flows (R4 - R13). */
@DisplayName("M3 Entry/Exit/Payment - Use-case scenarios (R4-R13)")
class ParkingLotScenarioTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 10, 10, 0);
    private ParkingLot lot;
    private final PaymentProcessor payments = new PaymentProcessor();

    @BeforeEach
    void setUp() {
        lot = new ParkingLot();
        lot.addSlot("C1", VehicleType.CAR);
        lot.addSlot("C2", VehicleType.CAR);
        lot.addSlot("E1", VehicleType.EV);
    }

    private static Vehicle car(String reg) {
        return new Vehicle(reg, VehicleType.CAR);
    }

    @Test
    @DisplayName("TC-UC-01: car enters -> ticket T0001, slot C1 occupied")
    void normalEntry() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        assertEquals("T0001", t.getId());
        assertEquals("C1", t.getSlot().getId());
        assertEquals(SlotState.OCCUPIED, lot.getSlot("C1").getState());
        assertEquals(1, lot.availableCount(VehicleType.CAR));
    }

    @Test
    @DisplayName("TC-UC-02: car exits after 2 h -> fee Rs.80, slot freed")
    void normalExit() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        Ticket closed = lot.exit(t.getId(), T0.plusHours(2));
        assertEquals(80, closed.getFee());
        assertTrue(closed.isClosed());
        assertEquals(SlotState.AVAILABLE, lot.getSlot("C1").getState());
        assertEquals(2, lot.availableCount(VehicleType.CAR));
        assertFalse(lot.isInside("KA01AB1234"));
    }

    @Test
    @DisplayName("TC-UC-03: same vehicle enters twice -> rejected")
    void duplicateEntrySameFormat() {
        lot.park(car("KA01AB1234"), T0, false);
        assertThrows(IllegalStateException.class, () -> lot.park(car("KA01AB1234"), T0, false));
        assertEquals(1, lot.occupiedCount());
    }

    @Test
    @DisplayName("TC-UC-04: same vehicle typed as 'KA 01 AB 1234' enters again -> rejected")
    void duplicateEntryDifferentFormat() {
        lot.park(car("KA01AB1234"), T0, false);
        assertThrows(IllegalStateException.class, () -> lot.park(car("KA 01 AB 1234"), T0, false),
                "The same vehicle must not be admitted twice just because the number was typed differently (R5)");
        assertEquals(1, lot.occupiedCount());
    }

    @Test
    @DisplayName("TC-UC-05: 'ka-01-ab-1234' enters -> ticket shows KA01AB1234")
    void registrationStoredNormalised() {
        Ticket t = assertDoesNotThrow(() -> lot.park(car("ka-01-ab-1234"), T0, false));
        assertEquals("KA01AB1234", t.getVehicle().getRegistrationNumber());
    }

    @Test
    @DisplayName("TC-UC-06: all car slots occupied -> ParkingFullException")
    void parkingFull() {
        lot.park(car("KA01AB0001"), T0, false);
        lot.park(car("KA01AB0002"), T0, false);
        ParkingFullException e = assertThrows(ParkingFullException.class,
                () -> lot.park(car("KA01AB0003"), T0, false));
        assertEquals("Parking full: no free slot for CAR", e.getMessage());
    }

    @Test
    @DisplayName("TC-UC-07: exit time before entry time -> rejected, ticket stays open")
    void exitBeforeEntry() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        assertThrows(IllegalArgumentException.class, () -> lot.exit(t.getId(), T0.minusMinutes(1)));
        assertFalse(t.isClosed());
        assertEquals(SlotState.OCCUPIED, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-UC-08: exit with unknown ticket T9999 -> rejected")
    void unknownTicket() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> lot.exit("T9999", T0));
        assertEquals("No active ticket T9999", e.getMessage());
    }

    @Test
    @DisplayName("TC-UC-09: lost ticket, registration typed 'ka-01-ab-1234' -> found, fee Rs.580")
    void lostTicketLookupIsFormatInsensitive() {
        lot.park(car("KA01AB1234"), T0, false);
        Ticket closed = assertDoesNotThrow(() -> lot.exitWithLostTicket("ka-01-ab-1234", T0.plusHours(2)),
                "Lost-ticket lookup must find the vehicle regardless of how the number is typed");
        assertEquals(580, closed.getFee());
    }

    @Test
    @DisplayName("TC-UC-10: EV reserves, checks in, stays 3 h, pays UPI exact Rs.90")
    void endToEndWithReservation() {
        ReservationService reservations = new ReservationService(lot);
        Vehicle ev = new Vehicle("KA51EV2024", VehicleType.EV);

        Reservation r = reservations.reserve(ev, T0, false);
        assertEquals(SlotState.RESERVED, lot.getSlot("E1").getState());

        Ticket t = reservations.checkIn(r.getId(), T0.plusMinutes(20));
        assertEquals(SlotState.OCCUPIED, lot.getSlot("E1").getState());

        Ticket closed = lot.exit(t.getId(), T0.plusMinutes(200));
        assertEquals(90, closed.getFee());

        PaymentReceipt receipt = payments.pay(closed, 90, PaymentMethod.UPI);
        assertEquals(0, receipt.getChange());
        assertTrue(closed.isPaid());
        assertEquals(SlotState.AVAILABLE, lot.getSlot("E1").getState());
    }

    @Test
    @DisplayName("TC-UC-11: paying a ticket before exit -> rejected")
    void payBeforeExit() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> payments.pay(t, 100, PaymentMethod.CASH));
        assertEquals("Ticket T0001 has not exited yet", e.getMessage());
    }

    @Test
    @DisplayName("TC-UC-12: paying the same ticket twice -> second payment rejected")
    void payTwice() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        Ticket closed = lot.exit(t.getId(), T0.plusHours(2));
        payments.pay(closed, 100, PaymentMethod.CASH);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> payments.pay(closed, 100, PaymentMethod.CASH));
        assertEquals("Ticket T0001 is already paid", e.getMessage());
    }

    @Test
    @DisplayName("TC-UC-14: isInside is true after entry (any format) and false after exit")
    void insideStatusFollowsEntryAndExit() {
        assertFalse(lot.isInside("KA01AB1234"));
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        assertTrue(lot.isInside("KA01AB1234"));
        assertTrue(lot.isInside("ka 01 ab 1234"));
        assertFalse(lot.isInside(null));
        lot.exit(t.getId(), T0.plusHours(1));
        assertFalse(lot.isInside("KA01AB1234"));
    }

    @Test
    @DisplayName("TC-UC-15: ticket duration is 125 min after exit; open ticket has no duration")
    void ticketDuration() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        assertThrows(IllegalStateException.class, t::durationMinutes);
        lot.exit(t.getId(), T0.plusMinutes(125));
        assertEquals(125, t.durationMinutes());
        assertEquals(T0.plusMinutes(125), t.getExitTime());
    }

    @Test
    @DisplayName("TC-UC-16: receipt and ticket summary show all payment details")
    void receiptDetails() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        lot.exit(t.getId(), T0.plusHours(2));
        PaymentReceipt receipt = payments.pay(t, 100, PaymentMethod.CASH);
        assertEquals("T0001", receipt.getTicketId());
        assertEquals(80, receipt.getFee());
        assertEquals(100, receipt.getAmountTendered());
        assertEquals(20, receipt.getChange());
        assertEquals(PaymentMethod.CASH, receipt.getMethod());
        assertEquals("Receipt for T0001 | fee Rs.80 | paid Rs.100 via CASH | change Rs.20", receipt.toString());
        assertTrue(t.toString().startsWith("Ticket T0001 | KA01AB1234 (CAR) | slot C1"));
        assertTrue(t.toString().contains("fee Rs.80"));
        assertTrue(t.toString().endsWith("| PAID"));
        assertEquals("C1 [CAR, AVAILABLE]", lot.getSlot("C1").toString());
    }

    @Test
    @DisplayName("TC-UC-17: closed tickets are kept as history; all slots are listed")
    void historyAndSlotListing() {
        Ticket t = lot.park(car("KA01AB1234"), T0, false);
        assertTrue(lot.getClosedTickets().isEmpty());
        lot.exit(t.getId(), T0.plusHours(1));
        assertEquals(1, lot.getClosedTickets().size());
        assertEquals("T0001", lot.getClosedTickets().get(0).getId());
        assertEquals(3, lot.getSlots().size());
    }

    @Test
    @DisplayName("TC-UC-13: three entries -> tickets T0001, T0002, T0003")
    void ticketNumbering() {
        assertEquals("T0001", lot.park(car("KA01AB0001"), T0, false).getId());
        assertEquals("T0002", lot.park(car("KA01AB0002"), T0, false).getId());
        assertEquals("T0003", lot.park(new Vehicle("KA01AB0003", VehicleType.EV), T0, false).getId());
    }
}
