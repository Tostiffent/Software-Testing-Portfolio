package com.smartparking.model;

import java.time.Duration;
import java.time.LocalDateTime;

/** A parking ticket issued at entry and closed at exit. */
public class Ticket {

    private final String id;
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final LocalDateTime entryTime;
    private final boolean member;
    private LocalDateTime exitTime;
    private Integer fee;
    private boolean paid;

    public Ticket(String id, Vehicle vehicle, ParkingSlot slot, LocalDateTime entryTime, boolean member) {
        this.id = id;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = entryTime;
        this.member = member;
    }

    public void close(LocalDateTime exitTime, int fee) {
        this.exitTime = exitTime;
        this.fee = fee;
    }

    public void markPaid() {
        this.paid = true;
    }

    public boolean isClosed() {
        return exitTime != null;
    }

    public long durationMinutes() {
        if (exitTime == null) {
            throw new IllegalStateException("Ticket " + id + " is still open");
        }
        return Duration.between(entryTime, exitTime).toMinutes();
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

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public boolean isMember() {
        return member;
    }

    public Integer getFee() {
        return fee;
    }

    public boolean isPaid() {
        return paid;
    }

    @Override
    public String toString() {
        return "Ticket " + id + " | " + vehicle + " | slot " + slot.getId() + " | in " + entryTime
                + (exitTime != null ? " | out " + exitTime + " | fee Rs." + fee : "")
                + (paid ? " | PAID" : "");
    }
}
