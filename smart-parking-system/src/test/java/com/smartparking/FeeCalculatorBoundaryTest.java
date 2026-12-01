package com.smartparking;

import com.smartparking.model.VehicleType;
import com.smartparking.service.FeeCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Boundary Value Analysis on parking duration (R8, R9, R10). */
@DisplayName("M4 Fee calculation - Boundary Value Analysis (R8-R10)")
class FeeCalculatorBoundaryTest {

    private final FeeCalculator calculator = new FeeCalculator();

    @Test
    @DisplayName("TC-FEE-01: CAR parked -1 min -> rejected")
    void negativeDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(VehicleType.CAR, -1, false));
    }

    @ParameterizedTest(name = "{0}: {1} parked {2} min -> Rs.{3}")
    @CsvSource({
            // grace period (R8)
            "TC-FEE-02, CAR, 0, 0",
            "TC-FEE-03, CAR, 1, 0",
            "TC-FEE-04, CAR, 14, 0",
            "TC-FEE-05, CAR, 15, 0",
            "TC-FEE-06, CAR, 16, 40",
            // hourly rounding (R9)
            "TC-FEE-07, CAR, 59, 40",
            "TC-FEE-08, CAR, 60, 40",
            "TC-FEE-09, CAR, 61, 80",
            "TC-FEE-10, CAR, 119, 80",
            "TC-FEE-11, CAR, 120, 80",
            "TC-FEE-12, CAR, 121, 120",
            // daily cap (R10)
            "TC-FEE-13, CAR, 420, 280",
            "TC-FEE-14, CAR, 421, 300",
            "TC-FEE-15, CAR, 1439, 300",
            "TC-FEE-16, CAR, 1440, 300",
            "TC-FEE-17, CAR, 1441, 340",
            "TC-FEE-18, CAR, 2880, 600",
            // other vehicle types
            "TC-FEE-19, MOTORCYCLE, 61, 40",
            "TC-FEE-20, EV, 61, 60",
            "TC-FEE-21, MOTORCYCLE, 1439, 150",
            "TC-FEE-22, EV, 1439, 250",
    })
    void feeAtBoundary(String tcId, VehicleType type, long minutes, int expectedFee) {
        assertEquals(expectedFee, calculator.calculate(type, minutes, false),
                tcId + ": wrong fee for " + type + " parked " + minutes + " min");
    }
}
