# 3. Decision Table Testing

**Idea:** when the output depends on a *combination* of conditions, list every combination (rule) in a table and derive one test case per rule. This catches errors in how business rules interact.

---

## 3.1 Fee rules: member discount × lost ticket × grace period (Requirements R8, R11)

Vehicle = CAR (₹40/h). "Outside grace" stay = 120 min (parking charge ₹80). "Within grace" stay = 10 min (₹0).

- **R11:** Member discount (10 %) applies to the **parking charge only**. The ₹500 lost-ticket penalty is **never** discounted.

### Conditions and actions


|                                      | Rule 1 | Rule 2 | Rule 3  | Rule 4  | Rule 5 | Rule 6 | Rule 7  | Rule 8  |
| ------------------------------------ | ------ | ------ | ------- | ------- | ------ | ------ | ------- | ------- |
| **C1** Member?                       | N      | N      | N       | N       | Y      | Y      | Y       | Y       |
| **C2** Ticket lost?                  | N      | N      | Y       | Y       | N      | N      | Y       | Y       |
| **C3** Stay within grace (≤ 15 min)? | Y      | N      | Y       | N       | Y      | N      | Y       | N       |
| **A1** Parking charge                | 0      | 80     | 0       | 80      | 0      | 80     | 0       | 80      |
| **A2** Member discount (10 % of A1)  | –      | –      | –       | –       | 0      | −8     | 0       | −8      |
| **A3** Lost-ticket penalty           | –      | –      | +500    | +500    | –      | –      | +500    | +500    |
| **Total fee (₹)**                    | **0**  | **80** | **500** | **580** | **0**  | **72** | **500** | **572** |


### Test cases


| TC ID    | Rule | Member | Lost | Duration | Expected fee |
| -------- | ---- | ------ | ---- | -------- | ------------ |
| TC-DT-01 | 1    | N      | N    | 10 min   | ₹0           |
| TC-DT-02 | 2    | N      | N    | 120 min  | ₹80          |
| TC-DT-03 | 3    | N      | Y    | 10 min   | ₹500         |
| TC-DT-04 | 4    | N      | Y    | 120 min  | ₹580         |
| TC-DT-05 | 5    | Y      | N    | 10 min   | ₹0           |
| TC-DT-06 | 6    | Y      | N    | 120 min  | ₹72          |
| TC-DT-07 | 7    | Y      | Y    | 10 min   | ₹500         |
| TC-DT-08 | 8    | Y      | Y    | 120 min  | ₹572         |


### Integration check through the ParkingLot


| TC ID      | Scenario                                                                | Expected fee |
| ---------- | ----------------------------------------------------------------------- | ------------ |
| TC-DT-09   | Member car parks 2 h, exits with lost ticket (`exitWithLostTicket`)     | ₹572         |
| TC-DT-10   | Non-member car parks 2 h, exits with lost ticket                        | ₹580         |
| TC-DT-11 ★ | Member car reserves, checks in, stays 2 h (rule 6 via reservation path) | ₹72          |


★ Added after mutation-testing analysis: a mutant that dropped the member flag on reservations survived.

---

## 3.2 Entry decision: can the vehicle be admitted? (Requirements R4, R5, R6)


|                                            | Rule 1                  | Rule 2                 | Rule 3                 | Rule 4                         |
| ------------------------------------------ | ----------------------- | ---------------------- | ---------------------- | ------------------------------ |
| **C1** Vehicle already inside?             | Y                       | N                      | N                      | N                              |
| **C2** Slot of own type free?              | –                       | Y                      | N                      | N                              |
| **C3** Fallback slot free (EV → CAR only)? | –                       | –                      | Y                      | N                              |
| **Action**                                 | Reject "already inside" | Allocate own-type slot | Allocate fallback slot | Reject "parking full"          |
| **Test cases**                             | TC-UC-03, TC-UC-04      | TC-VEH-01..03          | TC-VEH-04              | TC-VEH-05, TC-VEH-06, TC-UC-06 |


