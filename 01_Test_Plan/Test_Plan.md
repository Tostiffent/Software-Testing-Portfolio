# Test Plan — Smart Parking Management System (SPMS)

| Field | Value |
|-------|-------|
| Document ID | SPMS-TP-01 |
| Version | 1.0 |
| Application | Smart Parking Management System v1.0 (Java 17 / Maven) |
| Prepared by | Rayyaan Farhan (Test Lead) |
| Reviewed by | Whole team |
| Standard followed | IEEE 829 (adapted) |

---

## 1. Introduction

This plan describes the scope, approach, resources and schedule of the testing activities for the Smart Parking Management System (SPMS). SPMS manages vehicle entry/exit, slot allocation, reservations, parking-fee calculation and payment for a multi-level parking facility.

## 2. Requirements Under Test (Test Basis)

| Req. ID | Module | Requirement |
|---------|--------|-------------|
| **R1** | M1 Vehicle | A registration number is valid if, after removing spaces/hyphens and converting to upper case, it matches `SS DD L[L][L] NNNN` (2 letters state code, 2 digits district, 1–3 letters series, 4 digits). |
| **R2** | M1 Vehicle | Supported vehicle types are `MOTORCYCLE`, `CAR` and `EV`. A vehicle without a type is rejected. |
| **R3** | M2 Slot | A slot has exactly one state: `AVAILABLE`, `RESERVED`, `OCCUPIED`, `OUT_OF_SERVICE`. Allowed transitions: AVAILABLE→RESERVED (reserve), AVAILABLE/RESERVED→OCCUPIED (occupy), RESERVED/OCCUPIED→AVAILABLE (release), AVAILABLE→OUT_OF_SERVICE (maintenance), OUT_OF_SERVICE→AVAILABLE (restore). All other transitions must be rejected. |
| **R4** | M3 Entry | On entry the system allocates a free slot of the vehicle's type and issues a ticket. An **EV** is allocated an EV slot; if none is free it falls back to a **CAR** slot. |
| **R5** | M3 Entry | A vehicle already inside the facility cannot enter again (same registration number in any format). |
| **R6** | M3 Entry | If no compatible slot is free, entry is refused with a "parking full" message. |
| **R7** | M3 Exit | On exit the fee is calculated, the ticket is closed and the slot becomes AVAILABLE. Exit time before entry time is rejected. |
| **R8** | M4 Fee | Stays of **0–15 minutes (inclusive)** are free (grace period). |
| **R9** | M4 Fee | Beyond grace, every started hour is charged (**rounded up**): Motorcycle ₹20/h, Car ₹40/h, EV ₹30/h. |
| **R10** | M4 Fee | Each 24-hour block is capped: Motorcycle ₹150, Car ₹300, EV ₹250. |
| **R11** | M4 Fee | Members get **10 % off the parking charge only**. A lost ticket adds a flat **₹500 penalty**, which is never discounted. |
| **R12** | M5 Reservation | A reservation holds a slot for **30 minutes (inclusive)**. Check-in after 30 minutes fails and the slot is released. A reservation can be cancelled. |
| **R13** | M6 Payment | Amount tendered must be ≥ fee. Cash returns change; Card/UPI require the exact amount. A ticket can be paid only once and only after exit. |

## 3. Scope

### 3.1 In scope (features to be tested)
All requirements R1–R13 above, across modules M1–M6, at **unit**, **integration** and **system (end-to-end scenario)** level.

### 3.2 Out of scope
- Physical hardware (boom barriers, ANPR cameras, sensors) — simulated by method calls.
- Real payment-gateway integration — payment is simulated.
- Performance / load testing, security penetration testing, UI look & feel.

## 4. Test Approach

| Level | What | How |
|-------|------|-----|
| Unit | Each class (validator, slot, fee calculator, payment) | JUnit 5, parameterised tests |
| Integration | ParkingLot + FeeCalculator + PaymentProcessor + ReservationService | JUnit 5 |
| System | End-to-end scenario: reserve → enter → exit → pay | JUnit 5 + manual run of console app |
| Regression | Full suite re-run after every defect fix | Maven + GitHub Actions CI |

### 4.1 Test design techniques

| Technique | Applied to | Document |
|-----------|-----------|----------|
| Equivalence Partitioning | Registration number (R1), vehicle type (R2/R4), payment method (R13) | [EP](../02_Test_Case_Design/01_Equivalence_Partitioning.md) |
| Boundary Value Analysis | Parking duration (R8–R10), reservation window (R12), amount tendered (R13), series length (R1) | [BVA](../02_Test_Case_Design/02_Boundary_Value_Analysis.md) |
| Decision Table | Fee rules: member × lost ticket × grace (R8, R11) | [Decision Table](../02_Test_Case_Design/03_Decision_Table.md) |
| State Transition | Slot life cycle (R3), reservation life cycle (R12) | [State Transition](../02_Test_Case_Design/04_State_Transition.md) |
| Use-case / scenario | Entry/exit flows (R4–R7) | [Scenarios](../02_Test_Case_Design/05_Use_Case_Scenarios.md) |

### 4.2 Additional activity
- **JUnit 5** automation of every designed test case (test IDs appear in `@DisplayName`).
- **JaCoCo** code-coverage measurement.
- **PIT mutation testing** to measure how good the tests are at catching injected faults.
- **GitHub Actions** CI to run the suite on every push.

## 5. Test Environment

| Item | Details |
|------|---------|
| OS | Ubuntu Linux 24.04 (team laptops), ubuntu-latest (CI) |
| Language / runtime | OpenJDK 17 (Java 17 language level) |
| Build tool | Apache Maven 3.8 |
| Frameworks | JUnit Jupiter 5.10, JaCoCo 0.8.12, PIT 1.15 |
| Version control | Git + GitHub |

## 6. Entry and Exit Criteria

**Entry criteria**
- Requirements R1–R13 baselined and reviewed.
- Application builds successfully (`mvn compile`).
- Test cases designed and peer-reviewed.

**Exit criteria**
- 100 % of designed test cases executed.
- 100 % pass rate in the final regression cycle; no open Critical/High defects.
- Line coverage ≥ 85 %, mutation score ≥ 75 %.

**Suspension / resumption**
- Suspend if the build fails or a blocker prevents > 30 % of tests from running; resume when a fixed build is delivered.

## 7. Defect Management

- Every failed test case is analysed; genuine failures are logged as `DEF-nnn` in [04_Defect_Reports](../04_Defect_Reports/).
- **Severity:** Critical (financial loss / blocks a core flow), High (wrong behaviour in a core flow), Medium (wrong behaviour with workaround), Low (cosmetic).
- **Priority:** P1 fix immediately, P2 fix in current cycle, P3 next release.
- **Life cycle:** New → Assigned → Fixed → Retested → Closed (or Reopened).

## 8. Deliverables

Test plan, test case design documents, test execution logs, defect reports, automated test scripts, coverage & mutation reports, test execution summary, screenshots, conclusion.

## 9. Schedule

| # | Activity | Owner |
|---|----------|-------|
| 1 | Requirement analysis & test plan | Rayyaan Farhan |
| 2 | Test case design (EP, BVA, DT, ST) | Rohan Rao |
| 3 | Test automation (JUnit, JaCoCo, PIT, CI) | Rayyaan Farhan |
| 4 | Execution cycles, defect logging, retesting | Sripaada Bhat |
| 5 | Test summary report, conclusion | Rayyaan Farhan, Rohan Rao + all |

## 10. Risks and Mitigation

| Risk | Impact | Mitigation |
|------|--------|-----------|
| Ambiguous fee rules (rounding, grace boundary) | Wrong expected results | Rules written as explicit requirements R8–R11 with worked examples |
| Time-dependent logic is hard to test | Flaky tests | All APIs take the time as a parameter (no system clock) |
| Fixing one defect may expose another | Missed defects | Full regression after every fix |
| Team availability | Schedule slip | Shared repo, CI, clear ownership |

## 11. Approvals

| Role | Name | Signature |
|------|------|-----------|
| Test Lead | Rayyaan Farhan (1MS23IS100) | |
| Faculty | Dr. Pushpalatha M. N. | |
