package com.smartparking.model;

/**
 * A single parking slot and its state machine (R3).
 *
 * <pre>
 *   AVAILABLE --reserve--> RESERVED
 *   AVAILABLE --occupy---> OCCUPIED
 *   RESERVED  --occupy---> OCCUPIED
 *   RESERVED  --release--> AVAILABLE   (reservation cancelled / expired)
 *   OCCUPIED  --release--> AVAILABLE   (vehicle exits)
 *   AVAILABLE --markOutOfService--> OUT_OF_SERVICE
 *   OUT_OF_SERVICE --restore--> AVAILABLE
 * </pre>
 */
public class ParkingSlot {

    private final String id;
    private final VehicleType type;
    private SlotState state = SlotState.AVAILABLE;

    public ParkingSlot(String id, VehicleType type) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Slot id is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Slot type is required");
        }
        this.id = id;
        this.type = type;
    }

    public void reserve() {
        if (state != SlotState.AVAILABLE) {
            throw invalid("reserve");
        }
        state = SlotState.RESERVED;
    }

    public void occupy() {
        if (state != SlotState.AVAILABLE && state != SlotState.RESERVED) {
            throw invalid("occupy");
        }
        state = SlotState.OCCUPIED;
    }

    public void release() {
        if (state != SlotState.OCCUPIED && state != SlotState.RESERVED) {
            throw invalid("release");
        }
        state = SlotState.AVAILABLE;
    }

    public void markOutOfService() {
        if (state != SlotState.AVAILABLE) {
            throw invalid("markOutOfService");
        }
        state = SlotState.OUT_OF_SERVICE;
    }

    public void restore() {
        if (state != SlotState.OUT_OF_SERVICE) {
            throw invalid("restore");
        }
        state = SlotState.AVAILABLE;
    }

    public boolean isAvailable() {
        return state == SlotState.AVAILABLE;
    }

    private IllegalStateException invalid(String event) {
        return new IllegalStateException("Cannot " + event + " slot " + id + " in state " + state);
    }

    public String getId() {
        return id;
    }

    public VehicleType getType() {
        return type;
    }

    public SlotState getState() {
        return state;
    }

    @Override
    public String toString() {
        return id + " [" + type + ", " + state + "]";
    }
}
