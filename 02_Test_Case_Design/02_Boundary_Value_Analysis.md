# 2. Boundary Value Analysis (BVA)

**Idea:** defects cluster at the edges of input ranges (`<` vs `<=`, off-by-one, rounding). For each boundary *b* we test *b − 1*, *b* and *b + 1*.

---

## 2.1 Parking duration → fee (Requirements R8, R9, R10)

Vehicle = **CAR** (₹40/hour, cap ₹300 per 24 h), non-member, ticket not lost.

```
 minutes:  -1 | 0 ........ 15 | 16 ...... 60 | 61 ..... 120 | 121 ... 420 | 421 ... 1440 | 1441 ...
 fee:     ERR |   ₹0 (grace)  |    ₹40       |    ₹80       |  ...  ₹280  | ₹300 (capped)| ₹300 + ₹40 ...
```

| TC ID | Boundary | Duration (min) | Expected fee | Reasoning |
|-------|----------|---------------:|-------------:|-----------|
| TC-FEE-01 | min − 1 | −1 | Error | Negative duration not allowed |
| TC-FEE-02 | min | 0 | ₹0 | Grace |
| TC-FEE-03 | min + 1 | 1 | ₹0 | Grace |
| TC-FEE-04 | grace − 1 | 14 | ₹0 | Grace |
| TC-FEE-05 | grace | **15** | **₹0** | Grace is *inclusive* (R8) |
| TC-FEE-06 | grace + 1 | 16 | ₹40 | First started hour |
| TC-FEE-07 | 1 h − 1 | 59 | ₹40 | 1 started hour |
| TC-FEE-08 | 1 h | 60 | ₹40 | Exactly 1 hour |
| TC-FEE-09 | 1 h + 1 | 61 | ₹80 | 2nd hour started → rounded **up** (R9) |
| TC-FEE-10 | 2 h − 1 | 119 | ₹80 | 2 started hours |
| TC-FEE-11 | 2 h | 120 | ₹80 | Exactly 2 hours |
| TC-FEE-12 | 2 h + 1 | 121 | ₹120 | 3rd hour started |
| TC-FEE-13 | below cap | 420 (7 h) | ₹280 | 7 × 40 |
| TC-FEE-14 | cap crossed | 421 | ₹300 | 8 × 40 = 320 → capped at 300 (R10) |
| TC-FEE-15 | day − 1 | 1439 | ₹300 | Capped |
| TC-FEE-16 | day | 1440 | ₹300 | Exactly one 24 h block |
| TC-FEE-17 | day + 1 | 1441 | ₹340 | 300 + 1 started hour |
| TC-FEE-18 | 2 days | 2880 | ₹600 | 2 × cap |
| TC-FEE-19 | rate (Motorcycle) | 61 | ₹40 | 2 × 20 |
| TC-FEE-20 | rate (EV) | 61 | ₹60 | 2 × 30 |
| TC-FEE-21 | cap (Motorcycle) | 1439 | ₹150 | Motorcycle cap |
| TC-FEE-22 | cap (EV) | 1439 | ₹250 | EV cap |

---

## 2.2 Reservation hold window (Requirement R12)

Reservation made at 10:00, held for 30 minutes (inclusive).

| TC ID | Boundary | Check-in time | Expected result |
|-------|----------|---------------|-----------------|
| TC-RES-01 | min | 10:00 (0 min) | Checked in, ticket issued |
| TC-RES-02 | limit − 1 | 10:29 | Checked in |
| TC-RES-03 | limit | **10:30** | Checked in (inclusive) |
| TC-RES-04 | limit + 1 | 10:31 | Rejected "expired", slot back to AVAILABLE |
| TC-RES-05 | limit (batch expiry) | `expireOverdue(10:30)` | 0 reservations expired |
| TC-RES-06 | limit + 1 (batch expiry) | `expireOverdue(10:31)` | 1 reservation expired, slot AVAILABLE |

---

## 2.3 Amount tendered (Requirement R13)

Fee = ₹80 (car, 2 h). Method = CASH.

| TC ID | Boundary | Amount | Expected result |
|-------|----------|-------:|-----------------|
| TC-PAY-01 | below 0 | −1 | Rejected "Amount cannot be negative" |
| TC-PAY-02 | 0 | 0 | Rejected "Insufficient amount" |
| TC-PAY-03 | fee − 1 | 79 | Rejected "Insufficient amount" |
| TC-PAY-04 | fee | **80** | Paid, change ₹0 |
| TC-PAY-05 | fee + 1 | 81 | Paid, change ₹1 |
| TC-PAY-06 | fee = 0 (grace stay) | 0 | Paid, change ₹0 |

---

## 2.4 Registration series length (Requirement R1)

Series must be 1–3 letters.

| TC ID | Series length | Input | Expected |
|-------|--------------:|-------|----------|
| TC-REG-14 | 0 (min − 1) | `KA011234` | Invalid |
| TC-REG-02 | 1 (min) | `DL04C5678` | Valid |
| TC-REG-01 | 2 | `KA01AB1234` | Valid |
| TC-REG-03 | 3 (max) | `MH12ABC4321` | Valid |
| TC-REG-15 | 4 (max + 1) | `KA01ABCD1234` | Invalid |
