package com.smartparking;

import com.smartparking.model.SlotState;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.ParkingFullException;
import com.smartparking.service.ParkingLot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Equivalence Partitioning on vehicle type / slot availability (R2, R4, R6). */
@DisplayName("M3 Slot allocation by vehicle type - Equivalence Partitioning (R4, R6)")
class VehicleAllocationTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 10, 10, 0);
    private ParkingLot lot;

    @BeforeEach
    void setUp() {
        lot = new ParkingLot();
        lot.addSlot("M1", VehicleType.MOTORCYCLE);
        lot.addSlot("C1", VehicleType.CAR);
        lot.addSlot("C2", VehicleType.CAR);
        lot.addSlot("E1", VehicleType.EV);
    }

    @Test
    @DisplayName("TC-VEH-01: motorcycle is allocated a motorcycle slot")
    void motorcycle() {
        Ticket t = lot.park(new Vehicle("KA01AB0001", VehicleType.MOTORCYCLE), T0, false);
        assertEquals("M1", t.getSlot().getId());
    }

    @Test
    @DisplayName("TC-VEH-02: car is allocated a car slot")
    void car() {
        Ticket t = lot.park(new Vehicle("KA01AB0002", VehicleType.CAR), T0, false);
        assertEquals("C1", t.getSlot().getId());
    }

    @Test
    @DisplayName("TC-VEH-03: EV is allocated an EV slot")
    void ev() {
        Ticket t = lot.park(new Vehicle("KA01AB0003", VehicleType.EV), T0, false);
        assertEquals("E1", t.getSlot().getId());
    }

    @Test
    @DisplayName("TC-VEH-04: EV falls back to a car slot when EV slots are full")
    void evFallsBackToCarSlot() {
        lot.park(new Vehicle("KA01EV0001", VehicleType.EV), T0, false);
        Ticket second = assertDoesNotThrow(
                () -> lot.park(new Vehicle("KA01EV0002", VehicleType.EV), T0, false),
                "EV must be allocated a free CAR slot when all EV slots are full (R4)");
        assertEquals("C1", second.getSlot().getId());
    }

    @Test
    @DisplayName("TC-VEH-05: car is refused when car slots are full, even if an EV slot is free")
    void carNeverUsesEvSlot() {
        lot.park(new Vehicle("KA01AB1001", VehicleType.CAR), T0, false);
        lot.park(new Vehicle("KA01AB1002", VehicleType.CAR), T0, false);
        assertThrows(ParkingFullException.class,
                () -> lot.park(new Vehicle("KA01AB1003", VehicleType.CAR), T0, false));
        assertEquals(SlotState.AVAILABLE, lot.getSlot("E1").getState());
    }

    @Test
    @DisplayName("TC-VEH-06: motorcycle is refused when motorcycle slots are full")
    void motorcycleFull() {
        lot.park(new Vehicle("KA01AB2001", VehicleType.MOTORCYCLE), T0, false);
        assertThrows(ParkingFullException.class,
                () -> lot.park(new Vehicle("KA01AB2002", VehicleType.MOTORCYCLE), T0, false));
    }
}
