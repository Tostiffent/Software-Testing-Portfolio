# Test Execution Log — Cycle 1 (initial execution)

| Field | Value |
|-------|-------|
| Build under test | SPMS v1.0 — commit `60d026c` |
| Executed on | 2026-12-02 |
| Executed with | `mvn test` (JUnit 5.10, Maven Surefire 3.2.5, OpenJDK 17) |
| Total executed | **117** |
| Passed | **92** |
| Failed | **25** |
| Skipped | 0 |
| Pass rate | **78.6 %** |

## Summary by module

| Module / technique | Executed | Passed | Failed |
|--------------------|---------:|-------:|-------:|
| M4 Fee rules - Decision Table (R8, R11) | 10 | 7 | 3 |
| M4 Fee calculation - Boundary Value Analysis (R8-R10) | 22 | 13 | 9 |
| M6 Payment - BVA and Equivalence Partitioning (R13) | 11 | 7 | 4 |
| M1 Vehicle registration - Equivalence Partitioning (R1, R2) | 20 | 17 | 3 |
| M5 Reservation - BVA and State Transition (R12) | 13 | 13 | 0 |
| M2 Slot life cycle - State Transition (R3) | 22 | 21 | 1 |
| M3 Entry/Exit/Payment - Use-case scenarios (R4-R13) | 13 | 9 | 4 |
| M3 Slot allocation by vehicle type - Equivalence Partitioning (R4, R6) | 6 | 5 | 1 |

## Detailed results

| TC ID | Test case | Status | Actual result | Defect |
|-------|-----------|--------|---------------|--------|
| TC-DT-01 | member=false, lostTicket=false, 10 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-DT-02 | member=false, lostTicket=false, 120 min -> Rs.80 | ✅ PASS | As expected |  |
| TC-DT-03 | member=false, lostTicket=true, 10 min -> Rs.500 | ✅ PASS | As expected |  |
| TC-DT-04 | member=false, lostTicket=true, 120 min -> Rs.580 | ✅ PASS | As expected |  |
| TC-DT-05 | member=true, lostTicket=false, 10 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-DT-06 | member=true, lostTicket=false, 120 min -> Rs.72 | ✅ PASS | As expected |  |
| TC-DT-07 | member=true, lostTicket=true, 10 min -> Rs.500 | ❌ FAIL | TC-DT-07: discount must apply to the parking charge only, never to the Rs.500 penalty ==> expected: <500> but was: <450> | [DEF-005](../../04_Defect_Reports/DEF-005.md) |
| TC-DT-08 | member=true, lostTicket=true, 120 min -> Rs.572 | ❌ FAIL | TC-DT-08: discount must apply to the parking charge only, never to the Rs.500 penalty ==> expected: <572> but was: <522> | [DEF-005](../../04_Defect_Reports/DEF-005.md) |
| TC-DT-09 | member car, 2 h, lost ticket exit -> Rs.572 | ❌ FAIL | expected: <572> but was: <522> | [DEF-005](../../04_Defect_Reports/DEF-005.md) |
| TC-DT-10 | non-member car, 2 h, lost ticket exit -> Rs.580 | ✅ PASS | As expected |  |
| TC-FEE-01 | CAR parked -1 min -> rejected | ✅ PASS | As expected |  |
| TC-FEE-02 | CAR parked 0 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-03 | CAR parked 1 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-04 | CAR parked 14 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-05 | CAR parked 15 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-06 | CAR parked 16 min -> Rs.40 | ❌ FAIL | TC-FEE-06: wrong fee for CAR parked 16 min ==> expected: <40> but was: <0> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-07 | CAR parked 59 min -> Rs.40 | ❌ FAIL | TC-FEE-07: wrong fee for CAR parked 59 min ==> expected: <40> but was: <0> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-08 | CAR parked 60 min -> Rs.40 | ✅ PASS | As expected |  |
| TC-FEE-09 | CAR parked 61 min -> Rs.80 | ❌ FAIL | TC-FEE-09: wrong fee for CAR parked 61 min ==> expected: <80> but was: <40> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-10 | CAR parked 119 min -> Rs.80 | ❌ FAIL | TC-FEE-10: wrong fee for CAR parked 119 min ==> expected: <80> but was: <40> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-11 | CAR parked 120 min -> Rs.80 | ✅ PASS | As expected |  |
| TC-FEE-12 | CAR parked 121 min -> Rs.120 | ❌ FAIL | TC-FEE-12: wrong fee for CAR parked 121 min ==> expected: <120> but was: <80> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-13 | CAR parked 420 min -> Rs.280 | ✅ PASS | As expected |  |
| TC-FEE-14 | CAR parked 421 min -> Rs.300 | ❌ FAIL | TC-FEE-14: wrong fee for CAR parked 421 min ==> expected: <300> but was: <280> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-15 | CAR parked 1439 min -> Rs.300 | ✅ PASS | As expected |  |
| TC-FEE-16 | CAR parked 1440 min -> Rs.300 | ✅ PASS | As expected |  |
| TC-FEE-17 | CAR parked 1441 min -> Rs.340 | ❌ FAIL | TC-FEE-17: wrong fee for CAR parked 1441 min ==> expected: <340> but was: <300> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-18 | CAR parked 2880 min -> Rs.600 | ✅ PASS | As expected |  |
| TC-FEE-19 | MOTORCYCLE parked 61 min -> Rs.40 | ❌ FAIL | TC-FEE-19: wrong fee for MOTORCYCLE parked 61 min ==> expected: <40> but was: <20> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-20 | EV parked 61 min -> Rs.60 | ❌ FAIL | TC-FEE-20: wrong fee for EV parked 61 min ==> expected: <60> but was: <30> | [DEF-002](../../04_Defect_Reports/DEF-002.md) |
| TC-FEE-21 | MOTORCYCLE parked 1439 min -> Rs.150 | ✅ PASS | As expected |  |
| TC-FEE-22 | EV parked 1439 min -> Rs.250 | ✅ PASS | As expected |  |
| TC-PAY-01 | fee Rs.80, tendered Rs.-1 -> rejected | ✅ PASS | As expected |  |
| TC-PAY-02 | fee Rs.80, tendered Rs.0 -> rejected | ✅ PASS | As expected |  |
| TC-PAY-03 | fee Rs.80, tendered Rs.79 -> rejected | ✅ PASS | As expected |  |
| TC-PAY-04 | fee Rs.80, tendered Rs.80 -> paid, change Rs.0 | ❌ FAIL | Insufficient amount: fee is Rs.80, tendered Rs.80 | [DEF-006](../../04_Defect_Reports/DEF-006.md) |
| TC-PAY-05 | fee Rs.80, tendered Rs.81 -> paid, change Rs.1 | ✅ PASS | As expected |  |
| TC-PAY-06 | fee Rs.0 (grace stay), tendered Rs.0 -> paid | ❌ FAIL | Insufficient amount: fee is Rs.0, tendered Rs.0 | [DEF-006](../../04_Defect_Reports/DEF-006.md) |
| TC-PAY-EP-01 | CASH Rs.100 for Rs.80 -> change Rs.20 | ✅ PASS | As expected |  |
| TC-PAY-EP-02 | CARD exact Rs.80 -> paid | ❌ FAIL | Insufficient amount: fee is Rs.80, tendered Rs.80 | [DEF-006](../../04_Defect_Reports/DEF-006.md) |
| TC-PAY-EP-03 | UPI exact Rs.80 -> paid | ❌ FAIL | Insufficient amount: fee is Rs.80, tendered Rs.80 | [DEF-006](../../04_Defect_Reports/DEF-006.md) |
| TC-PAY-EP-04 | CARD Rs.100 for Rs.80 -> rejected, exact amount required | ✅ PASS | As expected |  |
| TC-PAY-EP-05 | null payment method -> rejected | ✅ PASS | As expected |  |
| TC-REG-01 | "KA01AB1234" is valid | ✅ PASS | As expected |  |
| TC-REG-02 | "DL04C5678" is valid | ✅ PASS | As expected |  |
| TC-REG-03 | "MH12ABC4321" is valid | ✅ PASS | As expected |  |
| TC-REG-04 | "KA 01 AB 1234" is valid | ✅ PASS | As expected |  |
| TC-REG-05 | "KA-01-AB-1234" is valid | ✅ PASS | As expected |  |
| TC-REG-06 | "ka01ab1234" is valid | ❌ FAIL | TC-REG-06: expected 'ka01ab1234' to be accepted ==> expected: <true> but was: <false> | [DEF-001](../../04_Defect_Reports/DEF-001.md) |
| TC-REG-07 | "  Tn09bX0001 " is valid | ❌ FAIL | TC-REG-07: expected '  Tn09bX0001 ' to be accepted ==> expected: <true> but was: <false> | [DEF-001](../../04_Defect_Reports/DEF-001.md) |
| TC-REG-08 | null is invalid | ✅ PASS | As expected |  |
| TC-REG-09 | "" is invalid | ✅ PASS | As expected |  |
| TC-REG-10 | "   " is invalid | ✅ PASS | As expected |  |
| TC-REG-11 | "1201AB1234" is invalid | ✅ PASS | As expected |  |
| TC-REG-12 | "K01AB1234" is invalid | ✅ PASS | As expected |  |
| TC-REG-13 | "KAXXAB1234" is invalid | ✅ PASS | As expected |  |
| TC-REG-14 | "KA011234" is invalid | ✅ PASS | As expected |  |
| TC-REG-15 | "KA01ABCD1234" is invalid | ✅ PASS | As expected |  |
| TC-REG-16 | "KA01AB123" is invalid | ✅ PASS | As expected |  |
| TC-REG-17 | "KA01AB12345" is invalid | ✅ PASS | As expected |  |
| TC-REG-18 | "KA01AB12#4" is invalid | ✅ PASS | As expected |  |
| TC-REG-19 | "ka-01 ab-1234" is stored normalised as KA01AB1234 | ❌ FAIL | Invalid registration number: ka-01 ab-1234 | [DEF-001](../../04_Defect_Reports/DEF-001.md) |
| TC-REG-20 | vehicle without a type is rejected | ✅ PASS | As expected |  |
| TC-RES-01 | check-in 0 min after reserving -> accepted | ✅ PASS | As expected |  |
| TC-RES-02 | check-in 29 min after reserving -> accepted | ✅ PASS | As expected |  |
| TC-RES-03 | check-in 30 min after reserving -> accepted | ✅ PASS | As expected |  |
| TC-RES-04 | check-in 31 min after reserving -> expired, slot released | ✅ PASS | As expected |  |
| TC-RES-05 | expireOverdue at exactly 30 min expires nothing | ✅ PASS | As expected |  |
| TC-RES-06 | expireOverdue at 31 min expires the reservation | ✅ PASS | As expected |  |
| TC-RST-01 | reserve -> ACTIVE, slot RESERVED | ✅ PASS | As expected |  |
| TC-RST-02 | ACTIVE --checkIn--> CHECKED_IN, slot OCCUPIED | ✅ PASS | As expected |  |
| TC-RST-03 | ACTIVE --cancel--> CANCELLED, slot AVAILABLE | ✅ PASS | As expected |  |
| TC-RST-04 | CHECKED_IN --checkIn--> rejected | ✅ PASS | As expected |  |
| TC-RST-05 | CANCELLED --checkIn--> rejected | ✅ PASS | As expected |  |
| TC-RST-06 | EXPIRED --cancel--> rejected | ✅ PASS | As expected |  |
| TC-RST-07 | reserve when no slot is free -> ParkingFullException | ✅ PASS | As expected |  |
| TC-ST-01 | AVAILABLE --reserve--> RESERVED | ✅ PASS | As expected |  |
| TC-ST-02 | AVAILABLE --occupy--> OCCUPIED | ✅ PASS | As expected |  |
| TC-ST-03 | AVAILABLE --release--> rejected | ✅ PASS | As expected |  |
| TC-ST-04 | AVAILABLE --markOutOfService--> OUT_OF_SERVICE | ✅ PASS | As expected |  |
| TC-ST-05 | AVAILABLE --restore--> rejected | ✅ PASS | As expected |  |
| TC-ST-06 | RESERVED --reserve--> rejected | ✅ PASS | As expected |  |
| TC-ST-07 | RESERVED --occupy--> OCCUPIED | ✅ PASS | As expected |  |
| TC-ST-08 | RESERVED --release--> AVAILABLE | ✅ PASS | As expected |  |
| TC-ST-09 | RESERVED --markOutOfService--> rejected | ✅ PASS | As expected |  |
| TC-ST-10 | RESERVED --restore--> rejected | ✅ PASS | As expected |  |
| TC-ST-11 | OCCUPIED --reserve--> rejected | ✅ PASS | As expected |  |
| TC-ST-12 | OCCUPIED --occupy--> rejected | ✅ PASS | As expected |  |
| TC-ST-13 | OCCUPIED --release--> AVAILABLE | ✅ PASS | As expected |  |
| TC-ST-14 | OCCUPIED --markOutOfService--> rejected | ✅ PASS | As expected |  |
| TC-ST-15 | OCCUPIED --restore--> rejected | ✅ PASS | As expected |  |
| TC-ST-16 | OUT_OF_SERVICE --reserve--> rejected | ✅ PASS | As expected |  |
| TC-ST-17 | OUT_OF_SERVICE --occupy--> rejected | ❌ FAIL | TC-ST-17: 'occupy' must be rejected in state OUT_OF_SERVICE ==> Expected java.lang.IllegalStateException to be thrown, but nothing was thrown. | [DEF-003](../../04_Defect_Reports/DEF-003.md) |
| TC-ST-18 | OUT_OF_SERVICE --release--> rejected | ✅ PASS | As expected |  |
| TC-ST-19 | OUT_OF_SERVICE --markOutOfService--> rejected | ✅ PASS | As expected |  |
| TC-ST-20 | OUT_OF_SERVICE --restore--> AVAILABLE | ✅ PASS | As expected |  |
| TC-ST-21 | full cycle reserve -> occupy -> release -> out of service -> restore | ✅ PASS | As expected |  |
| TC-ST-22 | out-of-service slot is never allocated on entry | ✅ PASS | As expected |  |
| TC-UC-01 | car enters -> ticket T0001, slot C1 occupied | ✅ PASS | As expected |  |
| TC-UC-02 | car exits after 2 h -> fee Rs.80, slot freed | ✅ PASS | As expected |  |
| TC-UC-03 | same vehicle enters twice -> rejected | ✅ PASS | As expected |  |
| TC-UC-04 | same vehicle typed as 'KA 01 AB 1234' enters again -> rejected | ❌ FAIL | The same vehicle must not be admitted twice just because the number was typed differently (R5) ==> Expected java.lang.IllegalStateException to be thrown, but nothing was thrown. | [DEF-004](../../04_Defect_Reports/DEF-004.md) |
| TC-UC-05 | 'ka-01-ab-1234' enters -> ticket shows KA01AB1234 | ❌ FAIL | Unexpected exception thrown: java.lang.IllegalArgumentException: Invalid registration number: ka-01-ab-1234 | [DEF-001](../../04_Defect_Reports/DEF-001.md) |
| TC-UC-06 | all car slots occupied -> ParkingFullException | ✅ PASS | As expected |  |
| TC-UC-07 | exit time before entry time -> rejected, ticket stays open | ✅ PASS | As expected |  |
| TC-UC-08 | exit with unknown ticket T9999 -> rejected | ✅ PASS | As expected |  |
| TC-UC-09 | lost ticket, registration typed 'ka-01-ab-1234' -> found, fee Rs.580 | ❌ FAIL | Lost-ticket lookup must find the vehicle regardless of how the number is typed ==> Unexpected exception thrown: java.lang.IllegalArgumentException: Vehicle ka-01-ab-1234 is not inside | [DEF-004](../../04_Defect_Reports/DEF-004.md) |
| TC-UC-10 | EV reserves, checks in, stays 3 h, pays UPI exact Rs.90 | ❌ FAIL | Insufficient amount: fee is Rs.90, tendered Rs.90 | [DEF-006](../../04_Defect_Reports/DEF-006.md) |
| TC-UC-11 | paying a ticket before exit -> rejected | ✅ PASS | As expected |  |
| TC-UC-12 | paying the same ticket twice -> second payment rejected | ✅ PASS | As expected |  |
| TC-UC-13 | three entries -> tickets T0001, T0002, T0003 | ✅ PASS | As expected |  |
| TC-VEH-01 | motorcycle is allocated a motorcycle slot | ✅ PASS | As expected |  |
| TC-VEH-02 | car is allocated a car slot | ✅ PASS | As expected |  |
| TC-VEH-03 | EV is allocated an EV slot | ✅ PASS | As expected |  |
| TC-VEH-04 | EV falls back to a car slot when EV slots are full | ❌ FAIL | EV must be allocated a free CAR slot when all EV slots are full (R4) ==> Unexpected exception thrown: com.smartparking.service.ParkingFullException: Parking full: no free slot for EV | [DEF-007](../../04_Defect_Reports/DEF-007.md) |
| TC-VEH-05 | car is refused when car slots are full, even if an EV slot is free | ✅ PASS | As expected |  |
| TC-VEH-06 | motorcycle is refused when motorcycle slots are full | ✅ PASS | As expected |  |
