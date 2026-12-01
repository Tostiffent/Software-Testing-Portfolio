package com.smartparking;

import com.smartparking.model.RegistrationValidator;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Equivalence Partitioning + BVA on series length for registration numbers (R1, R2). */
@DisplayName("M1 Vehicle registration - Equivalence Partitioning (R1, R2)")
class RegistrationValidatorTest {

    @ParameterizedTest(name = "{0}: \"{1}\" is valid")
    @CsvSource(delimiter = '|', value = {
            "TC-REG-01 | KA01AB1234",
            "TC-REG-02 | DL04C5678",
            "TC-REG-03 | MH12ABC4321",
            "TC-REG-04 | KA 01 AB 1234",
            "TC-REG-05 | KA-01-AB-1234",
            "TC-REG-06 | ka01ab1234",
            "TC-REG-07 | '  Tn09bX0001 '",
    })
    void validClasses(String tcId, String registration) {
        assertTrue(RegistrationValidator.isValid(registration),
                tcId + ": expected '" + registration + "' to be accepted");
    }

    @Test
    @DisplayName("TC-REG-08: null is invalid")
    void nullIsInvalid() {
        assertFalse(RegistrationValidator.isValid(null));
    }

    @ParameterizedTest(name = "{0}: \"{1}\" is invalid")
    @CsvSource(delimiter = '|', value = {
            "TC-REG-09 | ''",
            "TC-REG-10 | '   '",
            "TC-REG-11 | 1201AB1234",
            "TC-REG-12 | K01AB1234",
            "TC-REG-13 | KAXXAB1234",
            "TC-REG-14 | KA011234",
            "TC-REG-15 | KA01ABCD1234",
            "TC-REG-16 | KA01AB123",
            "TC-REG-17 | KA01AB12345",
            "TC-REG-18 | KA01AB12#4",
    })
    void invalidClasses(String tcId, String registration) {
        assertFalse(RegistrationValidator.isValid(registration),
                tcId + ": expected '" + registration + "' to be rejected");
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(registration, VehicleType.CAR));
    }

    @Test
    @DisplayName("TC-REG-19: \"ka-01 ab-1234\" is stored normalised as KA01AB1234")
    void storedNormalised() {
        Vehicle vehicle = new Vehicle("ka-01 ab-1234", VehicleType.CAR);
        assertEquals("KA01AB1234", vehicle.getRegistrationNumber());
    }

    @Test
    @DisplayName("TC-REG-21: same vehicle typed in two formats is the same vehicle (equals/hashCode)")
    void sameVehicleDifferentFormat() {
        Vehicle a = new Vehicle("KA01AB1234", VehicleType.CAR);
        Vehicle b = new Vehicle("ka 01-ab 1234", VehicleType.CAR);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new Vehicle("KA01AB1234", VehicleType.EV));
        assertNotEquals(a, new Vehicle("KA01AB9999", VehicleType.CAR));
        assertNotEquals(a, "KA01AB1234");
        assertEquals("KA01AB1234 (CAR)", a.toString());
    }

    @Test
    @DisplayName("TC-REG-20: vehicle without a type is rejected")
    void typeRequired() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Vehicle("KA01AB1234", null));
        assertEquals("Vehicle type is required", e.getMessage());
    }
}
