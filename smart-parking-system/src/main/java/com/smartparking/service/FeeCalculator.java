package com.smartparking.service;

import com.smartparking.model.VehicleType;

/**
 * Parking fee rules (R8 - R11).
 * <ul>
 *   <li>0-15 minutes (inclusive): free grace period</li>
 *   <li>after grace: every started hour is charged (rounded up)</li>
 *   <li>each 24-hour block is capped at the daily maximum</li>
 *   <li>members: 10% off the parking charge only</li>
 *   <li>lost ticket: flat Rs.500 penalty, never discounted</li>
 * </ul>
 */
public class FeeCalculator {

    public static final int GRACE_MINUTES = 15;
    public static final int LOST_TICKET_PENALTY = 500;
    public static final double MEMBER_DISCOUNT = 0.10;
    private static final int MINUTES_PER_DAY = 24 * 60;

    public int hourlyRate(VehicleType type) {
        switch (type) {
            case MOTORCYCLE: return 20;
            case CAR:        return 40;
            case EV:         return 30;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
    }

    public int dailyCap(VehicleType type) {
        switch (type) {
            case MOTORCYCLE: return 150;
            case CAR:        return 300;
            case EV:         return 250;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
    }

    /** Fee for a normal exit. */
    public int calculate(VehicleType type, long minutes, boolean member) {
        return calculate(type, minutes, member, false);
    }

    public int calculate(VehicleType type, long minutes, boolean member, boolean lostTicket) {
        if (type == null) {
            throw new IllegalArgumentException("Vehicle type is required");
        }
        if (minutes < 0) {
            throw new IllegalArgumentException("Duration cannot be negative: " + minutes);
        }

        int parkingCharge;
        if (minutes <= GRACE_MINUTES) { // grace period is inclusive (R8)
            parkingCharge = 0;
        } else {
            long fullDays = minutes / MINUTES_PER_DAY;
            long remainingMinutes = minutes % MINUTES_PER_DAY;
            long hours = (remainingMinutes + 59) / 60; // every started hour is charged
            long partial = Math.min(hours * hourlyRate(type), dailyCap(type));
            parkingCharge = (int) (fullDays * dailyCap(type) + partial);
        }

        // Member discount applies to the parking charge only (R11) ...
        double total = member ? parkingCharge * (1 - MEMBER_DISCOUNT) : parkingCharge;
        // ... the lost-ticket penalty is never discounted.
        if (lostTicket) {
            total += LOST_TICKET_PENALTY;
        }
        return (int) Math.round(total);
    }
}
