# Conclusion

## What we did

We took the **Smart Parking Management System** (vehicle registration, slot management, entry/exit, fee calculation, reservations and payments) through a complete software-testing life cycle:

1. **Test planning:** 13 testable requirements (R1–R13), scope, approach, environment, entry/exit criteria and risks ([Test Plan](01_Test_Plan/Test_Plan.md)).
2. **Test design:** **124 test cases** using Equivalence Partitioning, Boundary Value Analysis, Decision Tables, State Transition and use-case scenarios. A traceability matrix shows that every requirement is covered ([02_Test_Case_Design](02_Test_Case_Design/README.md)).
3. **Automation:** every test case automated in **JUnit 5**, with **JaCoCo** coverage, **PIT** mutation testing and **GitHub Actions** CI ([05_Test_Automation](05_Test_Automation/README.md)).
4. **Execution:** 4 execution cycles with actual results recorded for every test case ([03_Test_Execution](03_Test_Execution/README.md)).
5. **Defect management:** 8 defects reported, fixed one per commit, retested and closed ([04_Defect_Reports](04_Defect_Reports/README.md)).
6. **Reporting:** test summary report, HTML reports and screenshots ([06_Test_Reports](06_Test_Reports/Test_Summary_Report.md), [07_Screenshots](07_Screenshots/README.md)).

## Results

| | Start (v1.0) | End (v1.2) |
|---|---:|---:|
| Test cases passing | 92 / 117 (78.6 %) | **124 / 124 (100 %)** |
| Open defects | 7 known + 1 hidden | **0** |
| Line coverage | — | **95.6 %** |
| Mutation score | 84.3 % | **98.3 %** |

8 defects were found: 2 Critical, 3 High and 3 Medium. The two critical defects would have caused real damage in production:
- **DEF-002:** every partial hour was free, so the operator lost revenue on almost every ticket.
- **DEF-006:** paying the exact amount was refused, so no card or UPI payment could ever succeed.

## Key learnings

- **Each technique found different defects.** BVA found the off-by-one and rounding faults, the decision table found the wrong order of discount and penalty, state-transition testing found the out-of-service slot fault, and EP found the input-format faults. Using only one technique would have missed defects.
- **Boundaries matter most.** 3 of 8 defects sat exactly on a boundary (`<` vs `<=`).
- **Regression testing is essential.** DEF-008 was masked by DEF-002 and appeared only after that fix.
- **Coverage is not enough.** Mutation testing showed untested behaviour even at 87 % coverage and guided 7 targeted test cases.
- **Testability is a design decision.** Passing the time as a parameter made every time-based rule easy to test.

## Future work

- Add a REST API layer and test it with **Postman/Newman**.
- Add a web UI and automate end-to-end flows with **Selenium WebDriver**.
- Performance testing of slot allocation for large facilities (thousands of slots).
- Property-based testing of the fee calculator (e.g. the fee never decreases as the stay gets longer).
