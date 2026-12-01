# Test Execution Summary Report — Smart Parking Management System

| Field | Value |
|-------|-------|
| Document ID | SPMS-TSR-01 |
| Application | Smart Parking Management System (Java 17 / Maven) |
| Builds tested | v1.0 → v1.1 → v1.2 |
| Test plan | [SPMS-TP-01](../01_Test_Plan/Test_Plan.md) |
| Prepared by | Rayyaan Farhan (Test Lead) with Rohan Rao and Sripaada Bhat |

---

## 1. Summary

The team designed **124 test cases** using Equivalence Partitioning, Boundary Value Analysis, Decision Tables, State Transition and use-case scenarios. All of them were automated with JUnit 5 and run over **4 execution cycles**. **8 defects** were found (2 Critical, 3 High, 3 Medium); all were fixed, retested and **closed**. The final build passes **124 / 124** test cases with **95.6 % line coverage** and a **98.3 % mutation score**, so every exit criterion in the test plan is met.

**Recommendation:** v1.2 is fit for release for the features in scope.

## 2. Test scope covered

| Module | Requirements | Test cases | Final result |
|--------|--------------|-----------:|--------------|
| M1 Vehicle registration | R1, R2 | 21 | ✅ All pass |
| M2 Slot management | R3 | 22 | ✅ All pass |
| M3 Entry / Exit / allocation | R4–R7 | 23 | ✅ All pass |
| M4 Fee calculation | R8–R11 | 33 | ✅ All pass |
| M5 Reservation | R12 | 14 | ✅ All pass |
| M6 Payment | R13 | 11 | ✅ All pass |
| **Total** | **R1–R13 (100 %)** | **124** | **124 passed** |

## 3. Test case design summary

| Technique | Test cases | Defects it detected |
|-----------|-----------:|---------------------|
| Equivalence Partitioning | 32 | DEF-001, DEF-006, DEF-007 |
| Boundary Value Analysis | 34 | DEF-002, DEF-006, DEF-008 |
| Decision Table | 11 | DEF-005 |
| State Transition | 30 | DEF-003 |
| Use-case scenarios | 17 | DEF-001, DEF-004, DEF-006 |

## 4. Execution results by cycle

| Cycle | Build | Executed | Passed | Failed | Pass rate | New defects |
|-------|-------|---------:|-------:|-------:|----------:|-------------|
| 1 | v1.0 | 117 | 92 | 25 | 78.6 % | 7 |
| 2 | v1.1 | 117 | 116 | 1 | 99.1 % | 1 (masked) |
| 3 | v1.2 | 117 | 117 | 0 | 100 % | 0 |
| 4 (final) | v1.2 | 124 | 124 | 0 | **100 %** | 0 |

Detailed logs: [03_Test_Execution](../03_Test_Execution/README.md)

## 5. Defect summary

| ID | Title | Severity | Found | Status |
|----|-------|----------|-------|--------|
| [DEF-001](../04_Defect_Reports/DEF-001.md) | Lower-case registration numbers rejected | Medium | Cycle 1 | Closed |
| [DEF-002](../04_Defect_Reports/DEF-002.md) | Hours truncated instead of rounded up (under-charging) | Critical | Cycle 1 | Closed |
| [DEF-003](../04_Defect_Reports/DEF-003.md) | Out-of-service slot can be occupied | High | Cycle 1 | Closed |
| [DEF-004](../04_Defect_Reports/DEF-004.md) | Duplicate entry when number typed differently | High | Cycle 1 | Closed |
| [DEF-005](../04_Defect_Reports/DEF-005.md) | Member discount applied to lost-ticket penalty | Medium | Cycle 1 | Closed |
| [DEF-006](../04_Defect_Reports/DEF-006.md) | Exact payment rejected | Critical | Cycle 1 | Closed |
| [DEF-007](../04_Defect_Reports/DEF-007.md) | EV not given car slot when EV slots full | Medium | Cycle 1 | Closed |
| [DEF-008](../04_Defect_Reports/DEF-008.md) | 15-minute stay charged (grace boundary) | High | Cycle 2 | Closed |

| Severity | Count | Open |
|----------|------:|-----:|
| Critical | 2 | 0 |
| High | 3 | 0 |
| Medium | 3 | 0 |
| Low | 0 | 0 |
| **Total** | **8** | **0** |

**Defect density:** 8 defects in ≈ 300 executable lines of application code (≈ 27 defects / KLOC). The fee module (M4) had the most defects (3), which supports giving it the most test cases.

## 6. Coverage and test-suite quality

| Metric | Target (test plan) | Achieved | Met? |
|--------|-------------------:|---------:|:----:|
| Test cases executed | 100 % | 100 % (124/124) | ✅ |
| Pass rate (final cycle) | 100 % | 100 % | ✅ |
| Open Critical/High defects | 0 | 0 | ✅ |
| Line coverage (JaCoCo) | ≥ 85 % | 95.6 % | ✅ |
| Branch coverage (JaCoCo) | — | 84.6 % | — |
| Mutation score (PIT) | ≥ 75 % | 98.3 % | ✅ |

## 7. Generated reports in this folder

| Report | Open |
|--------|------|
| JUnit HTML test report (final cycle) | [junit-html-report/surefire-report.html](junit-html-report/surefire-report.html) |
| JaCoCo code-coverage report | [jacoco-coverage-report/index.html](jacoco-coverage-report/index.html) |
| PIT mutation report — round 1 (117 tests) | [pit-mutation-report-round1/index.html](pit-mutation-report-round1/index.html) |
| PIT mutation report — round 2 (124 tests) | [pit-mutation-report-round2/index.html](pit-mutation-report-round2/index.html) |

> GitHub shows HTML files as source. To view them rendered, download the repository (or the folder) and open the `index.html` files in a browser. Screenshots of each report are in [07_Screenshots](../07_Screenshots/).

## 8. Lessons learned

1. **Boundaries are where bugs live.** 3 of 8 defects were `<` vs `<=` or rounding faults, all found by BVA.
2. **Run a full regression after every fix.** DEF-008 was hidden by DEF-002 and appeared only after DEF-002 was fixed.
3. **Group failures by root cause.** 25 failed test cases in cycle 1 came from just 7 defects.
4. **Coverage ≠ effectiveness.** With 87 % coverage, mutation testing still found code where a fault would not have been detected. Seven targeted test cases raised the mutation score from 84 % to 98 %.
5. **Design for testability.** Passing time as a parameter (instead of reading the system clock) made time-based rules easy to test.

## 9. Sign-off

| Role | Name | Date | Signature |
|------|------|------|-----------|
| Test Lead & Automation | Rayyaan Farhan (1MS23IS100) | | |
| Test Designer | Rohan Rao (1MS23IS102) | | |
| Test Executor & Defect Analyst | Sripaada Bhat (1MS23IS138) | | |
