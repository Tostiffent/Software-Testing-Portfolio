package com.smartparking;

import com.smartparking.model.Reservation;
import com.smartparking.model.ReservationStatus;
import com.smartparking.model.SlotState;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.ParkingFullException;
import com.smartparking.service.ParkingLot;
import com.smartparking.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** BVA on the 30-minute hold window + state transition of the reservation life cycle (R12). */
@DisplayName("M5 Reservation - BVA and State Transition (R12)")
class ReservationServiceTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 10, 10, 0);
    private ParkingLot lot;
    private ReservationService service;
    private final Vehicle car = new Vehicle("TN09BX0001", VehicleType.CAR);

    @BeforeEach
    void setUp() {
        lot = new ParkingLot();
        lot.addSlot("C1", VehicleType.CAR);
        service = new ReservationService(lot);
    }

    @ParameterizedTest(name = "{0}: check-in {1} min after reserving -> accepted")
    @CsvSource({"TC-RES-01, 0", "TC-RES-02, 29", "TC-RES-03, 30"})
    void checkInWithinWindow(String tcId, int minutesLater) {
        Reservation r = service.reserve(car, T0, false);
        Ticket ticket = service.checkIn(r.getId(), T0.plusMinutes(minutesLater));
        assertNotNull(ticket, tcId);
        assertEquals(ReservationStatus.CHECKED_IN, r.getStatus());
        assertEquals(SlotState.OCCUPIED, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RES-04: check-in 31 min after reserving -> expired, slot released")
    void checkInAfterWindow() {
        Reservation r = service.reserve(car, T0, false);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> service.checkIn(r.getId(), T0.plusMinutes(31)));
        assertEquals("Reservation R0001 has expired", e.getMessage());
        assertEquals(ReservationStatus.EXPIRED, r.getStatus());
        assertEquals(SlotState.AVAILABLE, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RES-05: expireOverdue at exactly 30 min expires nothing")
    void batchExpiryAtLimit() {
        Reservation r = service.reserve(car, T0, false);
        assertEquals(0, service.expireOverdue(T0.plusMinutes(30)));
        assertEquals(ReservationStatus.ACTIVE, r.getStatus());
    }

    @Test
    @DisplayName("TC-RES-06: expireOverdue at 31 min expires the reservation")
    void batchExpiryAfterLimit() {
        Reservation r = service.reserve(car, T0, false);
        assertEquals(1, service.expireOverdue(T0.plusMinutes(31)));
        assertEquals(ReservationStatus.EXPIRED, r.getStatus());
        assertEquals(SlotState.AVAILABLE, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RST-01: reserve -> ACTIVE, slot RESERVED")
    void reserve() {
        Reservation r = service.reserve(car, T0, false);
        assertEquals(ReservationStatus.ACTIVE, r.getStatus());
        assertEquals(SlotState.RESERVED, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RST-02: ACTIVE --checkIn--> CHECKED_IN, slot OCCUPIED")
    void checkIn() {
        Reservation r = service.reserve(car, T0, false);
        service.checkIn(r.getId(), T0.plusMinutes(5));
        assertEquals(ReservationStatus.CHECKED_IN, r.getStatus());
        assertEquals(SlotState.OCCUPIED, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RST-03: ACTIVE --cancel--> CANCELLED, slot AVAILABLE")
    void cancel() {
        Reservation r = service.reserve(car, T0, false);
        service.cancel(r.getId());
        assertEquals(ReservationStatus.CANCELLED, r.getStatus());
        assertEquals(SlotState.AVAILABLE, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RST-04: CHECKED_IN --checkIn--> rejected")
    void doubleCheckIn() {
        Reservation r = service.reserve(car, T0, false);
        service.checkIn(r.getId(), T0.plusMinutes(5));
        assertThrows(IllegalStateException.class, () -> service.checkIn(r.getId(), T0.plusMinutes(6)));
    }

    @Test
    @DisplayName("TC-RST-05: CANCELLED --checkIn--> rejected")
    void checkInAfterCancel() {
        Reservation r = service.reserve(car, T0, false);
        service.cancel(r.getId());
        assertThrows(IllegalStateException.class, () -> service.checkIn(r.getId(), T0.plusMinutes(5)));
        assertEquals(SlotState.AVAILABLE, lot.getSlot("C1").getState());
    }

    @Test
    @DisplayName("TC-RST-06: EXPIRED --cancel--> rejected")
    void cancelAfterExpiry() {
        Reservation r = service.reserve(car, T0, false);
        service.expireOverdue(T0.plusMinutes(31));
        assertThrows(IllegalStateException.class, () -> service.cancel(r.getId()));
    }

    @Test
    @DisplayName("TC-RST-08: vehicle already inside cannot check in to a reservation")
    void checkInWhileAlreadyInside() {
        lot.addSlot("C2", VehicleType.CAR);
        lot.park(car, T0, false);                       // car takes C1
        Reservation r = service.reserve(car, T0, false); // C2 reserved for the same car
        assertThrows(IllegalStateException.class, () -> service.checkIn(r.getId(), T0.plusMinutes(5)));
        assertEquals(ReservationStatus.ACTIVE, r.getStatus());
        assertEquals(SlotState.RESERVED, lot.getSlot("C2").getState());
        assertEquals(1, lot.occupiedCount());
    }

    @Test
    @DisplayName("TC-RST-07: reserve when no slot is free -> ParkingFullException")
    void reserveWhenFull() {
        service.reserve(car, T0, false);
        assertThrows(ParkingFullException.class,
                () -> service.reserve(new Vehicle("TN09BX0002", VehicleType.CAR), T0, false));
    }
}
