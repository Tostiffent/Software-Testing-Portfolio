# 04 — Defect Reports

Every failed test case was analysed. Genuine product faults were logged as defects (one report per defect, linked below). Failed test cases are linked to their defect in [`tc_defect_map.csv`](tc_defect_map.csv) and in the [execution logs](../03_Test_Execution/).

**Life cycle used:** New → Assigned → Fixed → Retested → Closed (Reopened if the retest fails).
**Severity:** Critical = financial loss / core flow blocked · High = wrong behaviour in a core flow · Medium = wrong behaviour with a workaround · Low = cosmetic.

## Defect log

| ID | Title | Module | Req. | Severity | Priority | Found in | Fixed in | Status |
|----|-------|--------|------|----------|----------|----------|----------|--------|
| [DEF-001](DEF-001.md) | Lower-case / mixed-case registration numbers are rejected | M1 Vehicle Registration | R1 | Medium | P2 | Cycle 1 | — | **New** |
| [DEF-002](DEF-002.md) | Parking hours are truncated instead of rounded up — customers under-charged | M4 Fee Calculation | R9, R10 | Critical | P1 | Cycle 1 | — | **New** |
| [DEF-003](DEF-003.md) | An OUT_OF_SERVICE slot can be occupied | M2 Slot Management | R3 | High | P1 | Cycle 1 | — | **New** |
| [DEF-004](DEF-004.md) | Same vehicle can enter twice if its number is typed in a different format | M3 Entry / Exit | R5, R1 | High | P1 | Cycle 1 | — | **New** |
| [DEF-005](DEF-005.md) | Member discount is also applied to the lost-ticket penalty | M4 Fee Calculation | R11 | Medium | P2 | Cycle 1 | — | **New** |
| [DEF-006](DEF-006.md) | Paying the exact amount is rejected as "insufficient" | M6 Payment | R13 | Critical | P1 | Cycle 1 | — | **New** |
| [DEF-007](DEF-007.md) | EV is refused when EV slots are full although car slots are free | M3 Entry / Exit | R4 | Medium | P2 | Cycle 1 | — | **New** |

## Defect statistics

| Metric | Value |
|--------|------:|
| Total defects logged | 7 |
| Closed | 0 |
| Open | 7 |
| Severity — Critical | 2 |
| Severity — High | 2 |
| Severity — Medium | 3 |

### Defects by module

| Module | Defects |
|--------|--------:|
| M1 Vehicle Registration | 1 |
| M2 Slot Management | 1 |
| M3 Entry / Exit | 2 |
| M4 Fee Calculation | 2 |
| M6 Payment | 1 |
