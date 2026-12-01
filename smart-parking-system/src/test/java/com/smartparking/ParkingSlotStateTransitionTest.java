package com.smartparking;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.SlotState;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.ParkingFullException;
import com.smartparking.service.ParkingLot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** State transition testing of the slot life cycle - all 20 state/event pairs (R3). */
@DisplayName("M2 Slot life cycle - State Transition (R3)")
class ParkingSlotStateTransitionTest {

    @ParameterizedTest(name = "{0}: {1} --{2}--> {3}")
    @CsvSource({
            "TC-ST-01, AVAILABLE, reserve, RESERVED",
            "TC-ST-02, AVAILABLE, occupy, OCCUPIED",
            "TC-ST-04, AVAILABLE, markOutOfService, OUT_OF_SERVICE",
            "TC-ST-07, RESERVED, occupy, OCCUPIED",
            "TC-ST-08, RESERVED, release, AVAILABLE",
            "TC-ST-13, OCCUPIED, release, AVAILABLE",
            "TC-ST-20, OUT_OF_SERVICE, restore, AVAILABLE",
    })
    void validTransition(String tcId, SlotState from, String event, SlotState expected) {
        ParkingSlot slot = slotIn(from);
        fire(slot, event);
        assertEquals(expected, slot.getState(), tcId);
    }

    @ParameterizedTest(name = "{0}: {1} --{2}--> rejected")
    @CsvSource({
            "TC-ST-03, AVAILABLE, release",
            "TC-ST-05, AVAILABLE, restore",
            "TC-ST-06, RESERVED, reserve",
            "TC-ST-09, RESERVED, markOutOfService",
            "TC-ST-10, RESERVED, restore",
            "TC-ST-11, OCCUPIED, reserve",
            "TC-ST-12, OCCUPIED, occupy",
            "TC-ST-14, OCCUPIED, markOutOfService",
            "TC-ST-15, OCCUPIED, restore",
            "TC-ST-16, OUT_OF_SERVICE, reserve",
            "TC-ST-17, OUT_OF_SERVICE, occupy",
            "TC-ST-18, OUT_OF_SERVICE, release",
            "TC-ST-19, OUT_OF_SERVICE, markOutOfService",
    })
    void invalidTransition(String tcId, SlotState from, String event) {
        ParkingSlot slot = slotIn(from);
        assertThrows(IllegalStateException.class, () -> fire(slot, event),
                tcId + ": '" + event + "' must be rejected in state " + from);
        assertEquals(from, slot.getState(), tcId + ": state must not change after a rejected event");
    }

    @Test
    @DisplayName("TC-ST-21: full cycle reserve -> occupy -> release -> out of service -> restore")
    void fullCycle() {
        ParkingSlot slot = new ParkingSlot("C1", VehicleType.CAR);
        slot.reserve();
        slot.occupy();
        slot.release();
        slot.markOutOfService();
        slot.restore();
        assertEquals(SlotState.AVAILABLE, slot.getState());
    }

    @Test
    @DisplayName("TC-ST-22: out-of-service slot is never allocated on entry")
    void outOfServiceSlotNotAllocated() {
        ParkingLot lot = new ParkingLot();
        lot.addSlot("C1", VehicleType.CAR).markOutOfService();
        assertThrows(ParkingFullException.class,
                () -> lot.park(new Vehicle("KA01AB1234", VehicleType.CAR), LocalDateTime.now(), false));
        assertEquals(SlotState.OUT_OF_SERVICE, lot.getSlot("C1").getState());
    }

    /** Drives a fresh slot into the requested start state using only valid transitions. */
    private static ParkingSlot slotIn(SlotState state) {
        ParkingSlot slot = new ParkingSlot("C1", VehicleType.CAR);
        switch (state) {
            case RESERVED: slot.reserve(); break;
            case OCCUPIED: slot.occupy(); break;
            case OUT_OF_SERVICE: slot.markOutOfService(); break;
            default: break;
        }
        assertEquals(state, slot.getState(), "test setup");
        return slot;
    }

    private static void fire(ParkingSlot slot, String event) {
        switch (event) {
            case "reserve": slot.reserve(); break;
            case "occupy": slot.occupy(); break;
            case "release": slot.release(); break;
            case "markOutOfService": slot.markOutOfService(); break;
            case "restore": slot.restore(); break;
            default: throw new IllegalArgumentException("Unknown event " + event);
        }
    }
}
