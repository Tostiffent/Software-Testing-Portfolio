package com.smartparking;

import com.smartparking.model.Reservation;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.FeeCalculator;
import com.smartparking.service.ParkingLot;
import com.smartparking.service.ReservationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Decision table: member x lost ticket x grace period (R8, R11). */
@DisplayName("M4 Fee rules - Decision Table (R8, R11)")
class FeeDecisionTableTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 10, 10, 0);
    private final FeeCalculator calculator = new FeeCalculator();

    @ParameterizedTest(name = "{0}: member={1}, lostTicket={2}, {3} min -> Rs.{4}")
    @CsvSource({
            "TC-DT-01, false, false, 10, 0",
            "TC-DT-02, false, false, 120, 80",
            "TC-DT-03, false, true, 10, 500",
            "TC-DT-04, false, true, 120, 580",
            "TC-DT-05, true, false, 10, 0",
            "TC-DT-06, true, false, 120, 72",
            "TC-DT-07, true, true, 10, 500",
            "TC-DT-08, true, true, 120, 572",
    })
    void decisionTableRule(String tcId, boolean member, boolean lostTicket, long minutes, int expectedFee) {
        assertEquals(expectedFee, calculator.calculate(VehicleType.CAR, minutes, member, lostTicket),
                tcId + ": discount must apply to the parking charge only, never to the Rs.500 penalty");
    }

    @Test
    @DisplayName("TC-DT-09: member car, 2 h, lost ticket exit -> Rs.572")
    void memberLostTicketThroughParkingLot() {
        assertEquals(572, lostTicketExitFee(true));
    }

    @Test
    @DisplayName("TC-DT-10: non-member car, 2 h, lost ticket exit -> Rs.580")
    void nonMemberLostTicketThroughParkingLot() {
        assertEquals(580, lostTicketExitFee(false));
    }

    @Test
    @DisplayName("TC-DT-11: member discount is honoured for a reservation check-in (2 h -> Rs.72)")
    void memberDiscountViaReservation() {
        ParkingLot lot = new ParkingLot();
        lot.addSlot("C1", VehicleType.CAR);
        ReservationService reservations = new ReservationService(lot);
        Reservation r = reservations.reserve(new Vehicle("KA05MN4321", VehicleType.CAR), T0, true);
        Ticket t = reservations.checkIn(r.getId(), T0.plusMinutes(10));
        assertEquals(72, lot.exit(t.getId(), T0.plusMinutes(130)).getFee());
    }

    private int lostTicketExitFee(boolean member) {
        ParkingLot lot = new ParkingLot();
        lot.addSlot("C1", VehicleType.CAR);
        lot.park(new Vehicle("KA05MN4321", VehicleType.CAR), T0, member);
        Ticket closed = lot.exitWithLostTicket("KA05MN4321", T0.plusMinutes(120));
        return closed.getFee();
    }
}
