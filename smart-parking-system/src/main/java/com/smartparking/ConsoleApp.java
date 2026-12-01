package com.smartparking;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.PaymentMethod;
import com.smartparking.model.PaymentReceipt;
import com.smartparking.model.Reservation;
import com.smartparking.model.Ticket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import com.smartparking.service.FeeCalculator;
import com.smartparking.service.ParkingLot;
import com.smartparking.service.PaymentProcessor;
import com.smartparking.service.ReservationService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/**
 * Interactive console front end for the Smart Parking Management System.
 * Uses a simulated clock so that long stays can be demonstrated quickly (option 9).
 */
public class ConsoleApp {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final ParkingLot lot = new ParkingLot(new FeeCalculator());
    private final ReservationService reservations = new ReservationService(lot);
    private final PaymentProcessor payments = new PaymentProcessor();
    private final Map<String, Ticket> tickets = new HashMap<>();
    private final Scanner in = new Scanner(System.in);
    private LocalDateTime clock = LocalDateTime.now().withSecond(0).withNano(0);

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    ConsoleApp() {
        lot.addSlot("M1", VehicleType.MOTORCYCLE);
        lot.addSlot("M2", VehicleType.MOTORCYCLE);
        lot.addSlot("C1", VehicleType.CAR);
        lot.addSlot("C2", VehicleType.CAR);
        lot.addSlot("C3", VehicleType.CAR);
        lot.addSlot("E1", VehicleType.EV);
    }

    void run() {
        System.out.println("==============================================");
        System.out.println("   SMART PARKING MANAGEMENT SYSTEM  v1.2");
        System.out.println("==============================================");
        while (true) {
            printMenu();
            String choice = prompt("Choose");
            try {
                switch (choice) {
                    case "1": showSlots(); break;
                    case "2": entry(); break;
                    case "3": exit(false); break;
                    case "4": exit(true); break;
                    case "5": pay(); break;
                    case "6": reserve(); break;
                    case "7": checkIn(); break;
                    case "8": reservations.cancel(prompt("Reservation id")); System.out.println("Cancelled."); break;
                    case "9": advanceClock(); break;
                    case "10": maintenance(); break;
                    case "0": System.out.println("Goodbye."); return;
                    default: System.out.println("Unknown option.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Clock: " + clock.format(FMT));
        System.out.println(" 1 Show slots          2 Vehicle entry         3 Vehicle exit");
        System.out.println(" 4 Lost-ticket exit    5 Pay ticket            6 Reserve slot");
        System.out.println(" 7 Reservation check-in  8 Cancel reservation  9 Advance clock");
        System.out.println("10 Slot maintenance    0 Quit");
    }

    private void showSlots() {
        for (ParkingSlot slot : lot.getSlots()) {
            System.out.println("  " + slot);
        }
        for (VehicleType type : VehicleType.values()) {
            System.out.println("  Free " + type + ": " + lot.availableCount(type));
        }
    }

    private Vehicle readVehicle() {
        String reg = prompt("Registration number (e.g. KA01AB1234)");
        VehicleType type = VehicleType.valueOf(prompt("Type MOTORCYCLE/CAR/EV").toUpperCase(Locale.ROOT));
        return new Vehicle(reg, type);
    }

    private boolean readMember() {
        return prompt("Member? (y/n)").equalsIgnoreCase("y");
    }

    private void entry() {
        Vehicle vehicle = readVehicle();
        Ticket ticket = lot.park(vehicle, clock, readMember());
        tickets.put(ticket.getId(), ticket);
        System.out.println("Issued: " + ticket);
    }

    private void exit(boolean lost) {
        Ticket ticket = lost
                ? lot.exitWithLostTicket(prompt("Registration number"), clock)
                : lot.exit(prompt("Ticket id"), clock);
        System.out.println("Closed: " + ticket);
        System.out.println("Amount due: Rs." + ticket.getFee());
    }

    private void pay() {
        Ticket ticket = tickets.get(prompt("Ticket id"));
        if (ticket == null) {
            throw new IllegalArgumentException("Unknown ticket");
        }
        int amount = Integer.parseInt(prompt("Amount tendered"));
        PaymentMethod method = PaymentMethod.valueOf(prompt("Method CASH/CARD/UPI").toUpperCase(Locale.ROOT));
        PaymentReceipt receipt = payments.pay(ticket, amount, method);
        System.out.println(receipt);
    }

    private void reserve() {
        Reservation r = reservations.reserve(readVehicle(), clock, readMember());
        System.out.println("Reserved: " + r + " (held for " + ReservationService.HOLD_MINUTES + " min)");
    }

    private void checkIn() {
        Ticket ticket = reservations.checkIn(prompt("Reservation id"), clock);
        tickets.put(ticket.getId(), ticket);
        System.out.println("Issued: " + ticket);
    }

    private void advanceClock() {
        int minutes = Integer.parseInt(prompt("Minutes to advance"));
        clock = clock.plusMinutes(minutes);
        int expired = reservations.expireOverdue(clock);
        System.out.println("Clock is now " + clock.format(FMT) + (expired > 0 ? " (" + expired + " reservation(s) expired)" : ""));
    }

    private void maintenance() {
        ParkingSlot slot = lot.getSlot(prompt("Slot id").toUpperCase(Locale.ROOT));
        if (prompt("o = out of service, r = restore").equalsIgnoreCase("o")) {
            slot.markOutOfService();
        } else {
            slot.restore();
        }
        System.out.println(slot);
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }
}
