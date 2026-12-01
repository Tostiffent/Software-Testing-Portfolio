# Software Testing Portfolio — Smart Parking Management System

[![Tests](https://github.com/Tostiffent/Software-Testing-Portfolio/actions/workflows/tests.yml/badge.svg)](https://github.com/Tostiffent/Software-Testing-Portfolio/actions/workflows/tests.yml)
![Tests](https://img.shields.io/badge/tests-124%20passed-brightgreen)
![Coverage](https://img.shields.io/badge/line%20coverage-95.6%25-brightgreen)
![Mutation](https://img.shields.io/badge/mutation%20score-98.3%25-brightgreen)
![Defects](https://img.shields.io/badge/defects-8%20found%20%7C%200%20open-blue)

> **Subject:** Software Testing (Other Component — Online Portfolio using GitHub Activity)
> **Application under test:** Smart Parking Management System (SPMS)

---

## 1. Team Details

| # | Name | Register / Roll No. | Role in the project |
|---|------|---------------------|---------------------|
| 1 | Rayyaan Farhan | 1MS23IS100 | Test Lead & Automation Engineer — test plan, JUnit 5 suite, JaCoCo, PIT mutation testing, CI, test summary |
| 2 | Rohan Rao | 1MS23IS102 | Test Designer — EP, BVA, decision table, state transition and scenario test cases, traceability matrix |
| 3 | Sripaada Bhat | 1MS23IS138 | Test Executor & Defect Analyst — execution cycles, defect reports, retesting, screenshots |

- **Department:** Information Science & Engineering
- **Faculty in charge:** Dr. Pushpalatha M. N.
- **Institution:** Ramaiah Institute of Technology, Bangalore, India (Autonomous Institute, Affiliated to VTU)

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
├── .github/workflows/tests.yml  ← CI: runs tests, coverage and mutation testing on every push
├── Report/                     ← project report (Word + PDF)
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

---

## 6. Results at a Glance

| | |
|---|---|
| **Testing techniques** | Equivalence Partitioning · Boundary Value Analysis · Decision Table · State Transition · Use-case scenarios |
| **Test cases designed & executed** | **124** (117 from requirements + 7 added after mutation analysis) |
| **Execution cycles** | 4: 78.6 % → 99.1 % → 100 % → **100 %** pass |
| **Defects found** | **8** (2 Critical, 3 High, 3 Medium). All fixed, retested and closed |
| **Additional activity** | JUnit 5 automation + JaCoCo coverage (**95.6 %** lines) + PIT mutation testing (**98.3 %**) + GitHub Actions CI |

| Deliverable | Link |
|-------------|------|
| Test plan | [01_Test_Plan/Test_Plan.md](01_Test_Plan/Test_Plan.md) |
| Test case design + traceability matrix | [02_Test_Case_Design](02_Test_Case_Design/README.md) |
| Execution logs (actual results per cycle) | [03_Test_Execution](03_Test_Execution/README.md) |
| Defect log + 8 defect reports | [04_Defect_Reports](04_Defect_Reports/README.md) |
| Automation, coverage and mutation analysis | [05_Test_Automation](05_Test_Automation/README.md) |
| **Test execution summary report** | [06_Test_Reports/Test_Summary_Report.md](06_Test_Reports/Test_Summary_Report.md) |
| Screenshots | [07_Screenshots](07_Screenshots/README.md) |
| Conclusion | [Conclusion.md](Conclusion.md) |
| **Project report** (Word / PDF) | [Report/](Report/Software_Testing_Report_Smart_Parking.pdf) |

---

## 7. Team Contributions

| Member | Contribution | Main artefacts |
|--------|--------------|----------------|
| Rayyaan Farhan (1MS23IS100) | Requirement analysis (R1–R13), test plan, application code, JUnit 5 test suite, JaCoCo, PIT mutation testing, CI, defect fixes, test summary report | `01_Test_Plan/`, `smart-parking-system/`, `05_Test_Automation/`, `.github/`, `06_Test_Reports/` |
| Rohan Rao (1MS23IS102) | Test case design using EP, BVA, decision table, state transition and scenarios; traceability matrix; conclusion | `02_Test_Case_Design/`, `Conclusion.md` |
| Sripaada Bhat (1MS23IS138) | Executed the 4 test cycles, analysed failures, wrote and tracked defect reports, retesting, screenshots | `03_Test_Execution/`, `04_Defect_Reports/`, `07_Screenshots/` |
