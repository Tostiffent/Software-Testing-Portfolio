# Test Execution Log — Cycle 4 — final regression (suite extended after mutation analysis)

| Field | Value |
|-------|-------|
| Build under test | SPMS v1.2 — commit `242ea8c` |
| Executed on | 2026-12-02 |
| Executed with | `mvn test` (JUnit 5.10, Maven Surefire 3.2.5, OpenJDK 17) |
| Total executed | **124** |
| Passed | **124** |
| Failed | **0** |
| Skipped | 0 |
| Pass rate | **100.0 %** |

## Summary by module

| Module / technique | Executed | Passed | Failed |
|--------------------|---------:|-------:|-------:|
| M4 Fee rules - Decision Table (R8, R11) | 11 | 11 | 0 |
| M4 Fee calculation - Boundary Value Analysis (R8-R10) | 22 | 22 | 0 |
| M6 Payment - BVA and Equivalence Partitioning (R13) | 11 | 11 | 0 |
| M1 Vehicle registration - Equivalence Partitioning (R1, R2) | 21 | 21 | 0 |
| M5 Reservation - BVA and State Transition (R12) | 14 | 14 | 0 |
| M2 Slot life cycle - State Transition (R3) | 22 | 22 | 0 |
| M3 Entry/Exit/Payment - Use-case scenarios (R4-R13) | 17 | 17 | 0 |
| M3 Slot allocation by vehicle type - Equivalence Partitioning (R4, R6) | 6 | 6 | 0 |

## Detailed results

| TC ID | Test case | Status | Actual result | Defect |
|-------|-----------|--------|---------------|--------|
| TC-DT-01 | member=false, lostTicket=false, 10 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-DT-02 | member=false, lostTicket=false, 120 min -> Rs.80 | ✅ PASS | As expected |  |
| TC-DT-03 | member=false, lostTicket=true, 10 min -> Rs.500 | ✅ PASS | As expected |  |
| TC-DT-04 | member=false, lostTicket=true, 120 min -> Rs.580 | ✅ PASS | As expected |  |
| TC-DT-05 | member=true, lostTicket=false, 10 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-DT-06 | member=true, lostTicket=false, 120 min -> Rs.72 | ✅ PASS | As expected |  |
| TC-DT-07 | member=true, lostTicket=true, 10 min -> Rs.500 | ✅ PASS | As expected |  |
| TC-DT-08 | member=true, lostTicket=true, 120 min -> Rs.572 | ✅ PASS | As expected |  |
| TC-DT-09 | member car, 2 h, lost ticket exit -> Rs.572 | ✅ PASS | As expected |  |
| TC-DT-10 | non-member car, 2 h, lost ticket exit -> Rs.580 | ✅ PASS | As expected |  |
| TC-DT-11 | member discount is honoured for a reservation check-in (2 h -> Rs.72) | ✅ PASS | As expected |  |
| TC-FEE-01 | CAR parked -1 min -> rejected | ✅ PASS | As expected |  |
| TC-FEE-02 | CAR parked 0 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-03 | CAR parked 1 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-04 | CAR parked 14 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-05 | CAR parked 15 min -> Rs.0 | ✅ PASS | As expected |  |
| TC-FEE-06 | CAR parked 16 min -> Rs.40 | ✅ PASS | As expected |  |
| TC-FEE-07 | CAR parked 59 min -> Rs.40 | ✅ PASS | As expected |  |
| TC-FEE-08 | CAR parked 60 min -> Rs.40 | ✅ PASS | As expected |  |
| TC-FEE-09 | CAR parked 61 min -> Rs.80 | ✅ PASS | As expected |  |
| TC-FEE-10 | CAR parked 119 min -> Rs.80 | ✅ PASS | As expected |  |
| TC-FEE-11 | CAR parked 120 min -> Rs.80 | ✅ PASS | As expected |  |
| TC-FEE-12 | CAR parked 121 min -> Rs.120 | ✅ PASS | As expected |  |
| TC-FEE-13 | CAR parked 420 min -> Rs.280 | ✅ PASS | As expected |  |
| TC-FEE-14 | CAR parked 421 min -> Rs.300 | ✅ PASS | As expected |  |
| TC-FEE-15 | CAR parked 1439 min -> Rs.300 | ✅ PASS | As expected |  |
| TC-FEE-16 | CAR parked 1440 min -> Rs.300 | ✅ PASS | As expected |  |
| TC-FEE-17 | CAR parked 1441 min -> Rs.340 | ✅ PASS | As expected |  |
| TC-FEE-18 | CAR parked 2880 min -> Rs.600 | ✅ PASS | As expected |  |
| TC-FEE-19 | MOTORCYCLE parked 61 min -> Rs.40 | ✅ PASS | As expected |  |
| TC-FEE-20 | EV parked 61 min -> Rs.60 | ✅ PASS | As expected |  |
| TC-FEE-21 | MOTORCYCLE parked 1439 min -> Rs.150 | ✅ PASS | As expected |  |
| TC-FEE-22 | EV parked 1439 min -> Rs.250 | ✅ PASS | As expected |  |
| TC-PAY-01 | fee Rs.80, tendered Rs.-1 -> rejected | ✅ PASS | As expected |  |
| TC-PAY-02 | fee Rs.80, tendered Rs.0 -> rejected | ✅ PASS | As expected |  |
| TC-PAY-03 | fee Rs.80, tendered Rs.79 -> rejected | ✅ PASS | As expected |  |
| TC-PAY-04 | fee Rs.80, tendered Rs.80 -> paid, change Rs.0 | ✅ PASS | As expected |  |
| TC-PAY-05 | fee Rs.80, tendered Rs.81 -> paid, change Rs.1 | ✅ PASS | As expected |  |
| TC-PAY-06 | fee Rs.0 (grace stay), tendered Rs.0 -> paid | ✅ PASS | As expected |  |
| TC-PAY-EP-01 | CASH Rs.100 for Rs.80 -> change Rs.20 | ✅ PASS | As expected |  |
| TC-PAY-EP-02 | CARD exact Rs.80 -> paid | ✅ PASS | As expected |  |
| TC-PAY-EP-03 | UPI exact Rs.80 -> paid | ✅ PASS | As expected |  |
| TC-PAY-EP-04 | CARD Rs.100 for Rs.80 -> rejected, exact amount required | ✅ PASS | As expected |  |
| TC-PAY-EP-05 | null payment method -> rejected | ✅ PASS | As expected |  |
| TC-REG-01 | "KA01AB1234" is valid | ✅ PASS | As expected |  |
| TC-REG-02 | "DL04C5678" is valid | ✅ PASS | As expected |  |
| TC-REG-03 | "MH12ABC4321" is valid | ✅ PASS | As expected |  |
| TC-REG-04 | "KA 01 AB 1234" is valid | ✅ PASS | As expected |  |
| TC-REG-05 | "KA-01-AB-1234" is valid | ✅ PASS | As expected |  |
| TC-REG-06 | "ka01ab1234" is valid | ✅ PASS | As expected |  |
| TC-REG-07 | "  Tn09bX0001 " is valid | ✅ PASS | As expected |  |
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
| TC-REG-19 | "ka-01 ab-1234" is stored normalised as KA01AB1234 | ✅ PASS | As expected |  |
| TC-REG-20 | vehicle without a type is rejected | ✅ PASS | As expected |  |
| TC-REG-21 | same vehicle typed in two formats is the same vehicle (equals/hashCode) | ✅ PASS | As expected |  |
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
| TC-RST-08 | vehicle already inside cannot check in to a reservation | ✅ PASS | As expected |  |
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
| TC-ST-17 | OUT_OF_SERVICE --occupy--> rejected | ✅ PASS | As expected |  |
| TC-ST-18 | OUT_OF_SERVICE --release--> rejected | ✅ PASS | As expected |  |
| TC-ST-19 | OUT_OF_SERVICE --markOutOfService--> rejected | ✅ PASS | As expected |  |
| TC-ST-20 | OUT_OF_SERVICE --restore--> AVAILABLE | ✅ PASS | As expected |  |
| TC-ST-21 | full cycle reserve -> occupy -> release -> out of service -> restore | ✅ PASS | As expected |  |
| TC-ST-22 | out-of-service slot is never allocated on entry | ✅ PASS | As expected |  |
| TC-UC-01 | car enters -> ticket T0001, slot C1 occupied | ✅ PASS | As expected |  |
| TC-UC-02 | car exits after 2 h -> fee Rs.80, slot freed | ✅ PASS | As expected |  |
| TC-UC-03 | same vehicle enters twice -> rejected | ✅ PASS | As expected |  |
| TC-UC-04 | same vehicle typed as 'KA 01 AB 1234' enters again -> rejected | ✅ PASS | As expected |  |
| TC-UC-05 | 'ka-01-ab-1234' enters -> ticket shows KA01AB1234 | ✅ PASS | As expected |  |
| TC-UC-06 | all car slots occupied -> ParkingFullException | ✅ PASS | As expected |  |
| TC-UC-07 | exit time before entry time -> rejected, ticket stays open | ✅ PASS | As expected |  |
| TC-UC-08 | exit with unknown ticket T9999 -> rejected | ✅ PASS | As expected |  |
| TC-UC-09 | lost ticket, registration typed 'ka-01-ab-1234' -> found, fee Rs.580 | ✅ PASS | As expected |  |
| TC-UC-10 | EV reserves, checks in, stays 3 h, pays UPI exact Rs.90 | ✅ PASS | As expected |  |
| TC-UC-11 | paying a ticket before exit -> rejected | ✅ PASS | As expected |  |
| TC-UC-12 | paying the same ticket twice -> second payment rejected | ✅ PASS | As expected |  |
| TC-UC-13 | three entries -> tickets T0001, T0002, T0003 | ✅ PASS | As expected |  |
| TC-UC-14 | isInside is true after entry (any format) and false after exit | ✅ PASS | As expected |  |
| TC-UC-15 | ticket duration is 125 min after exit; open ticket has no duration | ✅ PASS | As expected |  |
| TC-UC-16 | receipt and ticket summary show all payment details | ✅ PASS | As expected |  |
| TC-UC-17 | closed tickets are kept as history; all slots are listed | ✅ PASS | As expected |  |
| TC-VEH-01 | motorcycle is allocated a motorcycle slot | ✅ PASS | As expected |  |
| TC-VEH-02 | car is allocated a car slot | ✅ PASS | As expected |  |
| TC-VEH-03 | EV is allocated an EV slot | ✅ PASS | As expected |  |
| TC-VEH-04 | EV falls back to a car slot when EV slots are full | ✅ PASS | As expected |  |
| TC-VEH-05 | car is refused when car slots are full, even if an EV slot is free | ✅ PASS | As expected |  |
| TC-VEH-06 | motorcycle is refused when motorcycle slots are full | ✅ PASS | As expected |  |
