package com.smartparking.service;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.RegistrationValidator;
import com.smartparking.model.SlotState;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Entry / exit, slot allocation and ticketing (R4 - R7). */
public class ParkingLot {

    private final Map<String, ParkingSlot> slots = new LinkedHashMap<>();
    private final Map<String, Ticket> activeTickets = new HashMap<>();
    private final Map<String, Ticket> activeByRegistration = new HashMap<>();
    private final List<Ticket> closedTickets = new ArrayList<>();
    private final FeeCalculator feeCalculator;
    private int ticketSequence = 0;

    public ParkingLot(FeeCalculator feeCalculator) {
        this.feeCalculator = feeCalculator;
    }

    public ParkingLot() {
        this(new FeeCalculator());
    }

    public ParkingSlot addSlot(String id, VehicleType type) {
        if (slots.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate slot id " + id);
        }
        ParkingSlot slot = new ParkingSlot(id, type);
        slots.put(id, slot);
        return slot;
    }

    public ParkingSlot getSlot(String id) {
        ParkingSlot slot = slots.get(id);
        if (slot == null) {
            throw new IllegalArgumentException("Unknown slot " + id);
        }
        return slot;
    }

    public List<ParkingSlot> getSlots() {
        return Collections.unmodifiableList(new ArrayList<>(slots.values()));
    }

    /** Vehicle enters: allocate a slot and issue a ticket. */
    public Ticket park(Vehicle vehicle, LocalDateTime entryTime, boolean member) {
        if (vehicle == null || entryTime == null) {
            throw new IllegalArgumentException("Vehicle and entry time are required");
        }
        ensureNotInside(vehicle);
        ParkingSlot slot = findAvailableSlot(vehicle.getType())
                .orElseThrow(() -> new ParkingFullException(vehicle.getType()));
        slot.occupy();
        return issueTicket(vehicle, slot, entryTime, member);
    }

    /** Vehicle with a reservation enters into its reserved slot (used by ReservationService). */
    Ticket parkInReservedSlot(Vehicle vehicle, ParkingSlot slot, LocalDateTime entryTime, boolean member) {
        ensureNotInside(vehicle);
        slot.occupy();
        return issueTicket(vehicle, slot, entryTime, member);
    }

    /** Vehicle exits with its ticket: compute fee, close ticket, free slot. */
    public Ticket exit(String ticketId, LocalDateTime exitTime) {
        Ticket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("No active ticket " + ticketId);
        }
        return close(ticket, exitTime, false);
    }

    /** Vehicle exits without its ticket: looked up by registration, penalty applied. */
    public Ticket exitWithLostTicket(String registrationNumber, LocalDateTime exitTime) {
        Ticket ticket = activeByRegistration.get(RegistrationValidator.normalize(registrationNumber));
        if (ticket == null) {
            throw new IllegalArgumentException("Vehicle " + registrationNumber + " is not inside");
        }
        return close(ticket, exitTime, true);
    }

    public int availableCount(VehicleType type) {
        int count = 0;
        for (ParkingSlot slot : slots.values()) {
            if (slot.getType() == type && slot.getState() == SlotState.AVAILABLE) {
                count++;
            }
        }
        return count;
    }

    public boolean isInside(String registrationNumber) {
        return registrationNumber != null
                && activeByRegistration.containsKey(RegistrationValidator.normalize(registrationNumber));
    }

    public int occupiedCount() {
        return activeTickets.size();
    }

    public List<Ticket> getClosedTickets() {
        return Collections.unmodifiableList(closedTickets);
    }

    /** Free slot of the vehicle's own type; an EV falls back to a CAR slot when no EV slot is free (R4). */
    Optional<ParkingSlot> findAvailableSlot(VehicleType type) {
        Optional<ParkingSlot> slot = firstFree(type);
        if (slot.isEmpty() && type == VehicleType.EV) {
            slot = firstFree(VehicleType.CAR);
        }
        return slot;
    }

    private Optional<ParkingSlot> firstFree(VehicleType type) {
        return slots.values().stream()
                .filter(s -> s.getType() == type && s.isAvailable())
                .findFirst();
    }

    private void ensureNotInside(Vehicle vehicle) {
        if (activeByRegistration.containsKey(vehicle.getRegistrationNumber())) {
            throw new IllegalStateException("Vehicle " + vehicle.getRegistrationNumber() + " is already inside");
        }
    }

    private Ticket issueTicket(Vehicle vehicle, ParkingSlot slot, LocalDateTime entryTime, boolean member) {
        String id = String.format("T%04d", ++ticketSequence);
        Ticket ticket = new Ticket(id, vehicle, slot, entryTime, member);
        activeTickets.put(id, ticket);
        activeByRegistration.put(vehicle.getRegistrationNumber(), ticket);
        return ticket;
    }

    private Ticket close(Ticket ticket, LocalDateTime exitTime, boolean lostTicket) {
        if (exitTime == null || exitTime.isBefore(ticket.getEntryTime())) {
            throw new IllegalArgumentException("Exit time cannot be before entry time");
        }
        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        int fee = feeCalculator.calculate(ticket.getVehicle().getType(), minutes, ticket.isMember(), lostTicket);
        ticket.close(exitTime, fee);
        ticket.getSlot().release();
        activeTickets.remove(ticket.getId());
        activeByRegistration.remove(ticket.getVehicle().getRegistrationNumber());
        closedTickets.add(ticket);
        return ticket;
    }
}
