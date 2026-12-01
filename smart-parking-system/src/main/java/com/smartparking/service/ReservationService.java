package com.smartparking.service;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.Reservation;
import com.smartparking.model.ReservationStatus;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Slot reservations held for 30 minutes (R12). */
public class ReservationService {

    public static final int HOLD_MINUTES = 30;

    private final ParkingLot parkingLot;
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private int sequence = 0;

    public ReservationService(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
    }

    public Reservation reserve(Vehicle vehicle, LocalDateTime at, boolean member) {
        if (vehicle == null || at == null) {
            throw new IllegalArgumentException("Vehicle and time are required");
        }
        ParkingSlot slot = parkingLot.findAvailableSlot(vehicle.getType())
                .orElseThrow(() -> new ParkingFullException(vehicle.getType()));
        slot.reserve();
        String id = String.format("R%04d", ++sequence);
        Reservation reservation = new Reservation(id, vehicle, slot, at, member);
        reservations.put(id, reservation);
        return reservation;
    }

    public Ticket checkIn(String reservationId, LocalDateTime at) {
        Reservation reservation = get(reservationId);
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Reservation " + reservationId + " is " + reservation.getStatus());
        }
        if (isOverdue(reservation, at)) {
            expire(reservation);
            throw new IllegalStateException("Reservation " + reservationId + " has expired");
        }
        Ticket ticket = parkingLot.parkInReservedSlot(
                reservation.getVehicle(), reservation.getSlot(), at, reservation.isMember());
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        return ticket;
    }

    public void cancel(String reservationId) {
        Reservation reservation = get(reservationId);
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Reservation " + reservationId + " is " + reservation.getStatus());
        }
        reservation.getSlot().release();
        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    /** Expires every active reservation whose hold window has passed. Returns how many expired. */
    public int expireOverdue(LocalDateTime now) {
        int expired = 0;
        for (Reservation reservation : reservations.values()) {
            if (reservation.getStatus() == ReservationStatus.ACTIVE && isOverdue(reservation, now)) {
                expire(reservation);
                expired++;
            }
        }
        return expired;
    }

    public Reservation get(String reservationId) {
        Reservation reservation = reservations.get(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Unknown reservation " + reservationId);
        }
        return reservation;
    }

    private boolean isOverdue(Reservation reservation, LocalDateTime at) {
        return at.isAfter(reservation.getReservedAt().plusMinutes(HOLD_MINUTES));
    }

    private void expire(Reservation reservation) {
        reservation.getSlot().release();
        reservation.setStatus(ReservationStatus.EXPIRED);
    }
}
