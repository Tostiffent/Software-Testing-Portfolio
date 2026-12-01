# 03 — Test Execution

All test cases were executed automatically with `mvn test` (JUnit 5). Each cycle folder contains:

- `Execution_Log.md`: every test case with its **actual result**, PASS/FAIL status and linked defect. It is generated from the Surefire XML by [`generate_execution_log.py`](../05_Test_Automation/tools/generate_execution_log.py).
- `console_output.txt`: the raw Maven console output.
- `raw-surefire-reports/`: the original JUnit XML/TXT reports.

## Execution cycles

| Cycle | Build | Purpose | Executed | Passed | Failed | Pass rate | Defects found | Log |
|-------|-------|---------|---------:|-------:|-------:|----------:|---------------|-----|
| 1 | v1.0 | First full execution | 117 | 92 | 25 | 78.6 % | DEF-001 … DEF-007 | [Cycle 1](Cycle_1/Execution_Log.md) |
| 2 | v1.1 (7 fixes) | Retest + full regression | 117 | 116 | 1 | 99.1 % | DEF-008 (masked defect) | [Cycle 2](Cycle_2/Execution_Log.md) |
| 3 | v1.2 (DEF-008 fix) | Retest + full regression | 117 | 117 | 0 | 100 % | — | [Cycle 3](Cycle_3/Execution_Log.md) |
| 4 (final) | v1.2 | Regression with suite extended after mutation testing | 124 | 124 | 0 | 100 % | — | [Cycle 4](Cycle_4_Final/Execution_Log.md) |

```mermaid
xychart-beta
    title "Failed test cases per cycle"
    x-axis ["Cycle 1", "Cycle 2", "Cycle 3", "Cycle 4"]
    y-axis "Failed tests" 0 --> 30
    bar [25, 1, 0, 0]
```

## Cycle 1 failures by module

| Module | Failed | Root defect(s) |
|--------|-------:|----------------|
| M4 Fee calculation (BVA) | 9 | DEF-002 |
| M6 Payment | 4 | DEF-006 |
| M3 Entry/Exit scenarios | 4 | DEF-001, DEF-004, DEF-006 |
| M1 Registration (EP) | 3 | DEF-001 |
| M4 Fee rules (Decision table) | 3 | DEF-005 |
| M2 Slot life cycle (State transition) | 1 | DEF-003 |
| M3 Slot allocation (EP) | 1 | DEF-007 |
| M5 Reservation | 0 | — |

## Observations

1. **BVA found the most defects.** 3 of the 8 defects (DEF-002, DEF-006, DEF-008) were off-by-one or rounding faults found exactly at a boundary.
2. **Several test cases can fail because of one defect.** DEF-002 alone caused 9 failures, so failures were grouped by root cause before logging defects. That's why 25 failures became 7 defects.
3. **Defect masking.** TC-FEE-05 (exactly 15 minutes) *passed* in cycle 1 even though the grace-period check was wrong, because DEF-002's truncation hid it. It failed only after DEF-002 was fixed. This is why a **full regression** is run after every fix, not just the failed tests.
4. The reservation module (M5) had no defects in any cycle.
