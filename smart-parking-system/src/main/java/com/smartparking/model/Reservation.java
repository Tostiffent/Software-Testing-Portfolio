package com.smartparking.model;

import java.time.LocalDateTime;

/** A slot held for a vehicle for a limited time window (R12). */
public class Reservation {

    private final String id;
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final LocalDateTime reservedAt;
    private final boolean member;
    private ReservationStatus status = ReservationStatus.ACTIVE;

    public Reservation(String id, Vehicle vehicle, ParkingSlot slot, LocalDateTime reservedAt, boolean member) {
        this.id = id;
        this.vehicle = vehicle;
        this.slot = slot;
        this.reservedAt = reservedAt;
        this.member = member;
    }

    public String getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSlot getSlot() {
        return slot;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public boolean isMember() {
        return member;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Reservation " + id + " | " + vehicle + " | slot " + slot.getId() + " | at " + reservedAt + " | " + status;
    }
}
