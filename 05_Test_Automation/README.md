# 05 — Test Automation (Additional Activity)

As the additional activity we automated **every designed test case** with **JUnit 5**, then measured the suite with **JaCoCo** (code coverage) and **PIT** (mutation testing). The suite runs on every push via **GitHub Actions**.

| Tool | Version | Purpose |
|------|---------|---------|
| JUnit Jupiter | 5.10.2 | Test framework: `@Test`, `@ParameterizedTest` + `@CsvSource` for EP/BVA/decision-table rows |
| Maven Surefire | 3.2.5 | Runs tests and writes XML/HTML reports (test case IDs come from `@DisplayName`) |
| JaCoCo | 0.8.12 | Line and branch coverage |
| PIT (pitest) | 1.15.8 | Mutation testing: checks whether the tests actually detect injected faults |
| GitHub Actions | — | Continuous integration: [`.github/workflows/tests.yml`](../.github/workflows/tests.yml) |

---

## 1. JUnit 5 test suite

Location: [`smart-parking-system/src/test/java/com/smartparking/`](../smart-parking-system/src/test/java/com/smartparking)

| Test class | Technique | Test cases | Count |
|------------|-----------|-----------|------:|
| [`RegistrationValidatorTest`](../smart-parking-system/src/test/java/com/smartparking/RegistrationValidatorTest.java) | Equivalence Partitioning, BVA | TC-REG-01…21 | 21 |
| [`VehicleAllocationTest`](../smart-parking-system/src/test/java/com/smartparking/VehicleAllocationTest.java) | Equivalence Partitioning | TC-VEH-01…06 | 6 |
| [`FeeCalculatorBoundaryTest`](../smart-parking-system/src/test/java/com/smartparking/FeeCalculatorBoundaryTest.java) | Boundary Value Analysis | TC-FEE-01…22 | 22 |
| [`FeeDecisionTableTest`](../smart-parking-system/src/test/java/com/smartparking/FeeDecisionTableTest.java) | Decision Table | TC-DT-01…11 | 11 |
| [`ParkingSlotStateTransitionTest`](../smart-parking-system/src/test/java/com/smartparking/ParkingSlotStateTransitionTest.java) | State Transition | TC-ST-01…22 | 22 |
| [`ReservationServiceTest`](../smart-parking-system/src/test/java/com/smartparking/ReservationServiceTest.java) | BVA, State Transition | TC-RES-01…06, TC-RST-01…08 | 14 |
| [`PaymentProcessorTest`](../smart-parking-system/src/test/java/com/smartparking/PaymentProcessorTest.java) | BVA, Equivalence Partitioning | TC-PAY-01…06, TC-PAY-EP-01…05 | 11 |
| [`ParkingLotScenarioTest`](../smart-parking-system/src/test/java/com/smartparking/ParkingLotScenarioTest.java) | Use-case scenarios | TC-UC-01…17 | 17 |
| **Total** | | | **124** |

### Design choices

- **One row = one test case.** BVA and decision-table cases are `@ParameterizedTest` + `@CsvSource` rows, so the test code reads like the design table:
  ```java
  @ParameterizedTest(name = "{0}: {1} parked {2} min -> Rs.{3}")
  @CsvSource({
          "TC-FEE-05, CAR, 15, 0",     // grace upper boundary
          "TC-FEE-06, CAR, 16, 40",    // grace + 1
          "TC-FEE-09, CAR, 61, 80",    // 1 h + 1 -> rounded up
  })
  void feeAtBoundary(String tcId, VehicleType type, long minutes, int expectedFee) { ... }
  ```
- **Every state/event pair** of the slot state machine is a row (7 valid + 13 invalid). Invalid transitions also check that the state **did not change**.
- **No system clock in the logic.** Every API takes the time as a parameter, so time-based rules (grace period, reservation expiry) are tested without waiting.
- **Traceability.** The TC ID is in every `@DisplayName`. [`tools/generate_execution_log.py`](tools/generate_execution_log.py) reads the Surefire XML and produces the execution logs in [03_Test_Execution](../03_Test_Execution/).

### How to run

```bash
cd smart-parking-system
mvn test                                        # JUnit suite
mvn verify                                      # + JaCoCo report  -> target/site/jacoco/index.html
mvn org.pitest:pitest-maven:mutationCoverage    # PIT report       -> target/pit-reports/index.html
mvn surefire-report:report-only                 # HTML test report -> target/site/surefire-report.html
python3 ../05_Test_Automation/tools/generate_execution_log.py target/surefire-reports out.md --cycle X --build Y
```

---

## 2. Code coverage (JaCoCo)

Final build (v1.2, 124 tests). `ConsoleApp` (the interactive UI) is excluded because it's tested manually.

| Metric | Covered | Coverage |
|--------|--------:|---------:|
| **Lines** | 284 / 297 | **95.6 %** |
| **Branches** | 115 / 136 | **84.6 %** |
| Instructions | 1252 / 1340 | 93.4 % |
| Methods | 91 / 92 | 98.9 % |

| Class | Lines | Line % | Branches | Branch % |
|-------|------:|-------:|---------:|---------:|
| service.FeeCalculator | 24/27 | 88.9 % | 15/18 | 83.3 % |
| service.ParkingLot | 69/73 | 94.5 % | 30/36 | 83.3 % |
| service.ReservationService | 43/45 | 95.6 % | 14/18 | 77.8 % |
| service.PaymentProcessor | 17/17 | 100 % | 15/16 | 93.8 % |
| model.ParkingSlot | 33/35 | 94.3 % | 19/22 | 86.4 % |
| model.Vehicle | 16/16 | 100 % | 11/12 | 91.7 % |
| model.RegistrationValidator | 6/7 | 85.7 % | 5/6 | 83.3 % |
| model.Ticket | 27/27 | 100 % | 6/8 | 75.0 % |
| model.Reservation | 16/17 | 94.1 % | — | — |
| model.PaymentReceipt | 13/13 | 100 % | — | — |

The uncovered lines are defensive guards for impossible inputs (e.g. `default:` branches of enum switches, null checks on internal calls). Full report: [06_Test_Reports/jacoco-coverage-report](../06_Test_Reports/jacoco-coverage-report/index.html).

---

## 3. Mutation testing (PIT)

**Why:** coverage only shows that code was *executed*, not that a test would *notice* if it were wrong. PIT makes small changes to the code (**mutants**), such as replacing `<` with `<=`, negating an `if`, or returning 0. It then re-runs the suite on each one. A mutant is **killed** if at least one test fails. A mutant that **survives** means a fault there would go unnoticed.

### Round 1 (original 117 test cases, after all defects were fixed)

| Metric | Value |
|--------|------:|
| Mutants generated | 172 |
| Killed | 145 |
| Survived | 3 |
| No coverage | 24 |
| **Mutation score** | **84.3 %** |
| Test strength (killed / covered) | 98.0 % |

**Surviving / uncovered mutants and what we did about them**

| Mutant (class · line · change) | What it told us | Action: new test case |
|--------------------------------|-----------------|------------------------|
| `ParkingLot.parkInReservedSlot` · removed call to `ensureNotInside` | No test checked that a vehicle **already inside** cannot also check in to a reservation (it could take two slots) | **TC-RST-08** |
| `ParkingLot.isInside` · negated conditional | No test asserted that `isInside` is **true** for a parked vehicle | **TC-UC-14** |
| `Reservation.isMember` · return false | Member discount was never checked on the **reservation** path | **TC-DT-11** |
| `Vehicle.equals / hashCode` (9 mutants, no coverage) | Vehicle equality never tested | **TC-REG-21** |
| `Ticket.durationMinutes / getExitTime / toString` (6, no coverage) | Duration shown to driver never tested | **TC-UC-15**, **TC-UC-16** |
| `PaymentReceipt` getters / `toString` (5, no coverage) | Receipt contents never checked | **TC-UC-16** |
| `ParkingLot.getSlots / getClosedTickets` (2, no coverage) | Slot listing and history never checked | **TC-UC-17** |

### Round 2 (124 test cases)

| Metric | Round 1 | Round 2 |
|--------|--------:|--------:|
| Mutants generated | 172 | 172 |
| Killed | 145 | **169** |
| Survived | 3 | 1 |
| No coverage | 24 | 2 |
| **Mutation score** | 84.3 % | **98.3 %** |
| Line coverage (mutated classes) | 87 % | 95 % |
| Test strength | 98 % | 99 % |

**Remaining 3 mutants (accepted):**
- `Vehicle.hashCode` → `return 0` **survives**. This is an *equivalent mutant*: a constant hash code is still a legal hash code (equal objects still have equal hashes), so no functional test can tell the difference.
- `Vehicle.equals` line 32 (`this == o` shortcut) has **no coverage**. It's a performance shortcut; the full field comparison gives the same answer.
- `Reservation.toString` has **no coverage**. It's only used by the console UI, which is tested manually.

Reports: [Round 1](../06_Test_Reports/pit-mutation-report-round1/index.html) · [Round 2](../06_Test_Reports/pit-mutation-report-round2/index.html)

> **Link to the defects we found:** PIT's *ConditionalsBoundaryMutator* injects exactly the `<` ↔ `<=` faults that we found by hand with BVA (DEF-006 payment `<=`, DEF-008 grace `<`). Mutation testing confirms that our BVA test cases now catch that whole class of fault.

---

## 4. Continuous Integration

[`.github/workflows/tests.yml`](../.github/workflows/tests.yml) runs `mvn verify` (tests + coverage) on every push and pull request, and uploads the test and coverage reports as build artifacts. The badge at the top of the main README shows the current status.
