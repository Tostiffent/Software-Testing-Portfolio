# Software Testing Portfolio — Smart Parking Management System

> **Subject:** Software Testing (Other Component — Online Portfolio using GitHub Activity)
> **Application under test:** Smart Parking Management System (SPMS)

---

## 1. Team Details

| # | Name | Register / Roll No. | Role in the project |
|---|------|---------------------|---------------------|
| 1 | _Member 1 name_ | _Reg. No._ | Test Lead — test plan, requirements analysis, test summary |
| 2 | _Member 2 name_ | _Reg. No._ | Test Designer — EP, BVA, decision table, state transition test cases |
| 3 | _Member 3 name_ | _Reg. No._ | Automation Engineer — JUnit 5 suite, JaCoCo coverage, PIT mutation testing, CI |
| 4 | _Member 4 name_ | _Reg. No._ | Test Executor & Defect Analyst — execution cycles, defect reports, retesting |

- **Course:** _Course / Programme_  **Semester / Section:** _Sem / Sec_
- **Faculty in charge:** _Faculty name_
- **Institution:** _Institution name_

---

## 2. Objectives

1. Understand a real-world application and identify its testable modules and functionalities.
2. Prepare a formal **test plan** (scope, approach, environment, entry/exit criteria, risks).
3. Design test cases using black-box techniques: **Equivalence Partitioning (EP)**, **Boundary Value Analysis (BVA)**, **Decision Tables** and **State Transition testing**.
4. **Execute** the test cases, record actual results and **identify, report and track defects** through their life cycle.
5. **Automate** the tests with **JUnit 5**, measure **code coverage (JaCoCo)** and evaluate test-suite strength with **mutation testing (PIT)**.
6. Maintain the work as a version-controlled GitHub portfolio with meaningful commits and CI.

---

## 3. Project Description

The **Smart Parking Management System** automates a multi-level parking facility:

| Module | Functionality |
|--------|---------------|
| **M1 Vehicle Registration** | Validates and normalises Indian registration numbers (e.g. `KA01AB1234`, `ka-01-ab-1234`) |
| **M2 Slot Management** | Each slot follows a state machine: `AVAILABLE → RESERVED → OCCUPIED → AVAILABLE`, plus `OUT_OF_SERVICE` for maintenance |
| **M3 Entry / Exit (Ticketing)** | Allocates a slot by vehicle type (EV may fall back to a car slot), issues tickets, blocks duplicate entry, frees slot on exit |
| **M4 Fee Calculation** | 15-min grace period, hourly charges rounded up, daily cap, 10 % member discount, ₹500 lost-ticket penalty |
| **M5 Reservation** | Pre-book a slot; reservation is held for 30 minutes, then expires |
| **M6 Payment** | Cash / Card / UPI; rejects under-payment, returns change for cash, exact amount for digital |

The application is written in **Java 17** (Maven project in [`smart-parking-system/`](smart-parking-system/)) and includes an interactive console front end.

---

## 4. Repository Structure

```
Software-Testing-Portfolio
├── README.md                    ← this file
├── smart-parking-system/        ← application under test + automated tests (Maven)
├── 01_Test_Plan/                ← IEEE-829 style test plan
├── 02_Test_Case_Design/         ← EP, BVA, decision table, state transition
├── 03_Test_Execution/           ← execution log per test cycle (actual results)
├── 04_Defect_Reports/           ← defect log + individual defect reports
├── 05_Test_Automation/          ← JUnit 5, JaCoCo, PIT mutation testing, CI
├── 06_Test_Reports/             ← test execution summary + generated HTML reports
├── 07_Screenshots/              ← evidence screenshots
└── Conclusion.md
```

---

## 5. How to Run

Requirements: **JDK 17+** and **Maven 3.8+**.

```bash
cd smart-parking-system
mvn test                                   # run the JUnit 5 suite
mvn verify                                 # tests + JaCoCo coverage report (target/site/jacoco)
mvn org.pitest:pitest-maven:mutationCoverage   # mutation testing (target/pit-reports)
mvn -q compile exec:java                   # launch the interactive console app
```
