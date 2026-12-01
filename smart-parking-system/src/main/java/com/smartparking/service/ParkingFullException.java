package com.smartparking.service;

import com.smartparking.model.VehicleType;

/** Thrown when no compatible slot is free (R6). */
public class ParkingFullException extends RuntimeException {
    public ParkingFullException(VehicleType type) {
        super("Parking full: no free slot for " + type);
    }
}
