# 5. Use-Case / Scenario Testing (Entry, Exit, Payment flows)

**Idea:** test complete user journeys (main flow + alternate/exception flows) to check that the modules work together.

## Use case UC-1: Park and leave

**Actor:** Driver **Main flow:** vehicle arrives → system allocates slot and issues ticket → driver parks → driver exits with ticket → fee is calculated → driver pays → slot is freed.

| TC ID | Req. | Scenario | Steps / input | Expected result |
|-------|------|----------|---------------|-----------------|
| TC-UC-01 | R4 | Normal entry | Car `KA01AB1234` enters at 10:00 | Ticket `T0001`, slot C1 → OCCUPIED, free car slots 2 → 1 |
| TC-UC-02 | R7, R9 | Normal exit | Exit `T0001` at 12:00 | Fee ₹80, ticket closed, C1 → AVAILABLE, free car slots back to 2 |
| TC-UC-03 | R5 | Duplicate entry (same format) | `KA01AB1234` enters twice | 2nd entry rejected "already inside" |
| TC-UC-04 | R5 | Duplicate entry (different format) | `KA01AB1234` inside; `KA 01 AB 1234` enters | Rejected "already inside" |
| TC-UC-05 | R1 | Registration stored normalised | `ka-01-ab-1234` enters | Ticket shows `KA01AB1234` |
| TC-UC-06 | R6 | Parking full | All car slots occupied; another car enters | `ParkingFullException` |
| TC-UC-07 | R7 | Exit before entry time | Entry 10:00, exit 09:59 | Rejected; ticket remains open |
| TC-UC-08 | R7 | Unknown ticket | Exit `T9999` | Rejected "No active ticket" |
| TC-UC-09 | R5, R11 | Lost ticket, registration typed differently | Parked as `KA01AB1234`, lost-ticket exit with `ka-01-ab-1234` after 2 h | Found; fee ₹580 |
| TC-UC-10 | R4–R13 | End-to-end with reservation | EV reserves 10:00 → checks in 10:20 → exits 13:20 → pays UPI exact | Fee ₹90, paid, slot AVAILABLE |
| TC-UC-11 | R13 | Pay before exit | Pay open ticket | Rejected "has not exited yet" |
| TC-UC-12 | R13 | Pay twice | Pay cash ₹100 for ₹80, then pay again | 2nd payment rejected "already paid" |
| TC-UC-13 | R4 | Ticket numbering | 3 vehicles enter | IDs `T0001`, `T0002`, `T0003` (unique, sequential) |
| TC-UC-14 ★ | R5 | "Is vehicle inside?" query | Before entry, after entry (two formats), after exit | false → true → false |
| TC-UC-15 ★ | R7 | Duration on ticket | Exit after 125 min; query open ticket | 125 min; open ticket rejected |
| TC-UC-16 ★ | R13 | Receipt details | Pay ₹100 cash for ₹80 | Receipt: T0001, fee 80, paid 100, CASH, change 20; ticket marked PAID |
| TC-UC-17 ★ | R7 | Ticket history & slot listing | One car enters and exits | 1 closed ticket in history; 3 slots listed |

★ Added after mutation-testing analysis (code that had no test coverage).
