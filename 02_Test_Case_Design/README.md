# 02 — Test Case Design

Test cases were derived from requirements **R1–R13** in the [Test Plan](../01_Test_Plan/Test_Plan.md) using four black-box techniques plus scenario testing.

| # | Technique | Document | Test cases |
|---|-----------|----------|-----------:|
| 1 | Equivalence Partitioning | [01_Equivalence_Partitioning.md](01_Equivalence_Partitioning.md) | 32 (TC-REG, TC-VEH, TC-PAY-EP) |
| 2 | Boundary Value Analysis | [02_Boundary_Value_Analysis.md](02_Boundary_Value_Analysis.md) | 34 (TC-FEE, TC-RES, TC-PAY) |
| 3 | Decision Table | [03_Decision_Table.md](03_Decision_Table.md) | 11 (TC-DT) |
| 4 | State Transition | [04_State_Transition.md](04_State_Transition.md) | 30 (TC-ST, TC-RST) |
| 5 | Use-case / Scenario | [05_Use_Case_Scenarios.md](05_Use_Case_Scenarios.md) | 17 (TC-UC) |
| | **Total** | | **124** |

117 test cases were designed up front from the requirements; 7 more (marked ★) were added after **mutation testing** showed parts of the code that the original suite did not check.

Every test case ID appears in the `@DisplayName` of the matching JUnit test in
[`smart-parking-system/src/test/java`](../smart-parking-system/src/test/java/com/smartparking), so results can be traced from the report back to this design.

## Requirements Traceability Matrix

| Req. | Description | Test cases |
|------|-------------|-----------|
| R1 | Registration number format & normalisation | TC-REG-01…21, TC-UC-05 |
| R2 | Supported vehicle types | TC-REG-20, TC-VEH-01…03 |
| R3 | Slot state machine | TC-ST-01…22 |
| R4 | Slot allocation by type, EV fallback | TC-VEH-01…04, TC-UC-01, TC-UC-13 |
| R5 | No duplicate entry | TC-UC-03, TC-UC-04, TC-UC-09, TC-UC-14 |
| R6 | Parking full | TC-VEH-05, TC-VEH-06, TC-UC-06, TC-ST-22 |
| R7 | Exit, slot release, time validation | TC-UC-02, TC-UC-07, TC-UC-08, TC-UC-15, TC-UC-17 |
| R8 | 15-minute grace (inclusive) | TC-FEE-01…06, TC-DT-01/03/05/07 |
| R9 | Hourly rate, rounded up | TC-FEE-06…13, TC-FEE-19, TC-FEE-20 |
| R10 | Daily cap | TC-FEE-14…18, TC-FEE-21, TC-FEE-22 |
| R11 | Member discount & lost-ticket penalty | TC-DT-01…11, TC-UC-09 |
| R12 | Reservation 30-min hold | TC-RES-01…06, TC-RST-01…08 |
| R13 | Payment rules | TC-PAY-01…06, TC-PAY-EP-01…05, TC-UC-10…12, TC-UC-16 |

Every requirement is covered by at least one test case.
