package com.smartparking.model;

import java.util.Objects;

/** A vehicle identified by its registration number (R1, R2). */
public final class Vehicle {

    private final String registrationNumber;
    private final VehicleType type;

    public Vehicle(String registrationNumber, VehicleType type) {
        if (!RegistrationValidator.isValid(registrationNumber)) {
            throw new IllegalArgumentException("Invalid registration number: " + registrationNumber);
        }
        if (type == null) {
            throw new IllegalArgumentException("Vehicle type is required");
        }
        this.registrationNumber = RegistrationValidator.normalize(registrationNumber);
        this.type = type;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleType getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        Vehicle other = (Vehicle) o;
        return registrationNumber.equals(other.registrationNumber) && type == other.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(registrationNumber, type);
    }

    @Override
    public String toString() {
        return registrationNumber + " (" + type + ")";
    }
}
