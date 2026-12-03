# 1. Equivalence Partitioning (EP)

**Idea:** split the input domain into classes whose members the system should treat the same way, then test one representative per class (valid and invalid). This gives high coverage with few test cases.

---

## 1.1 Registration number (Requirement R1)

Rule: after removing spaces/hyphens and converting to upper case, the value must match
`[A-Z]{2}` (state) + `[0-9]{2}` (district) + `[A-Z]{1,3}` (series) + `[0-9]{4}` (number).

### Equivalence classes


| Class | Type    | Description                           | Representative  |
| ----- | ------- | ------------------------------------- | --------------- |
| V1    | Valid   | Canonical upper-case, 2-letter series | `KA01AB1234`    |
| V2    | Valid   | 1-letter series                       | `DL04C5678`     |
| V3    | Valid   | 3-letter series                       | `MH12ABC4321`   |
| V4    | Valid   | Contains spaces                       | `KA 01 AB 1234` |
| V5    | Valid   | Contains hyphens                      | `KA-01-AB-1234` |
| V6    | Valid   | Lower-case letters                    | `ka01ab1234`    |
| V7    | Valid   | Mixed case + leading/trailing spaces  | `Tn09bX0001`    |
| I1    | Invalid | Null                                  | `null`          |
| I2    | Invalid | Empty / blank                         | `""`, `" "`     |
| I3    | Invalid | State code is numeric                 | `1201AB1234`    |
| I4    | Invalid | State code has 1 letter               | `K01AB1234`     |
| I5    | Invalid | District is alphabetic                | `KAXXAB1234`    |
| I6    | Invalid | Series missing                        | `KA011234`      |
| I7    | Invalid | Series has 4 letters                  | `KA01ABCD1234`  |
| I8    | Invalid | Number has 3 digits                   | `KA01AB123`     |
| I9    | Invalid | Number has 5 digits                   | `KA01AB12345`   |
| I10   | Invalid | Special character                     | `KA01AB12#4`    |


### Test cases


| TC ID       | Class       | Input                             | Expected result                                                                     |
| ----------- | ----------- | --------------------------------- | ----------------------------------------------------------------------------------- |
| TC-REG-01   | V1          | `KA01AB1234`                      | Valid                                                                               |
| TC-REG-02   | V2          | `DL04C5678`                       | Valid                                                                               |
| TC-REG-03   | V3          | `MH12ABC4321`                     | Valid                                                                               |
| TC-REG-04   | V4          | `KA 01 AB 1234`                   | Valid                                                                               |
| TC-REG-05   | V5          | `KA-01-AB-1234`                   | Valid                                                                               |
| TC-REG-06   | V6          | `ka01ab1234`                      | Valid                                                                               |
| TC-REG-07   | V7          | `Tn09bX0001`                      | Valid                                                                               |
| TC-REG-08   | I1          | `null`                            | Invalid                                                                             |
| TC-REG-09   | I2          | `""`                              | Invalid                                                                             |
| TC-REG-10   | I2          | `" "`                             | Invalid                                                                             |
| TC-REG-11   | I3          | `1201AB1234`                      | Invalid                                                                             |
| TC-REG-12   | I4          | `K01AB1234`                       | Invalid                                                                             |
| TC-REG-13   | I5          | `KAXXAB1234`                      | Invalid                                                                             |
| TC-REG-14   | I6          | `KA011234`                        | Invalid                                                                             |
| TC-REG-15   | I7          | `KA01ABCD1234`                    | Invalid                                                                             |
| TC-REG-16   | I8          | `KA01AB123`                       | Invalid                                                                             |
| TC-REG-17   | I9          | `KA01AB12345`                     | Invalid                                                                             |
| TC-REG-18   | I10         | `KA01AB12#4`                      | Invalid                                                                             |
| TC-REG-19   | V4/V5/V6    | `ka-01 ab-1234` normalised        | Stored as `KA01AB1234`                                                              |
| TC-REG-20   | I1          | `new Vehicle("KA01AB1234", null)` | Rejected: "Vehicle type is required"                                                |
| TC-REG-21 ★ | V1 vs V4/V6 | `KA01AB1234` and `ka 01-ab 1234`  | Same vehicle (`equals` true, same `hashCode`); different number or type → not equal |


★ Added after mutation-testing analysis (see [05_Test_Automation](../05_Test_Automation/README.md#3-mutation-testing-pit)).

---

## 1.2 Vehicle type and slot allocation (Requirements R2, R4, R6)


| Class | Description                                                   |
| ----- | ------------------------------------------------------------- |
| V-M   | Motorcycle with a free motorcycle slot                        |
| V-C   | Car with a free car slot                                      |
| V-E   | EV with a free EV slot                                        |
| V-EF  | EV, all EV slots full, car slot free (fallback)               |
| I-CF  | Car, all car slots full (EV slot free — must **not** be used) |
| I-MF  | Motorcycle, all motorcycle slots full                         |



| TC ID     | Class | Precondition             | Input             | Expected result         |
| --------- | ----- | ------------------------ | ----------------- | ----------------------- |
| TC-VEH-01 | V-M   | M1 free                  | Motorcycle enters | Allocated M1            |
| TC-VEH-02 | V-C   | C1 free                  | Car enters        | Allocated C1            |
| TC-VEH-03 | V-E   | E1 free                  | EV enters         | Allocated E1            |
| TC-VEH-04 | V-EF  | E1 occupied, C1 free     | EV enters         | Allocated C1 (fallback) |
| TC-VEH-05 | I-CF  | C1, C2 occupied, E1 free | Car enters        | `ParkingFullException`  |
| TC-VEH-06 | I-MF  | M1 occupied              | Motorcycle enters | `ParkingFullException`  |


---

## 1.3 Payment method (Requirement R13)


| Class  | Description                          |
| ------ | ------------------------------------ |
| V-CASH | Cash, amount ≥ fee → change returned |
| V-DIG  | Card / UPI with exact amount         |
| I-DIG  | Card / UPI with more than the fee    |
| I-NULL | No payment method                    |



| TC ID        | Class  | Fee | Input         | Expected result                   |
| ------------ | ------ | --- | ------------- | --------------------------------- |
| TC-PAY-EP-01 | V-CASH | ₹80 | CASH ₹100     | Paid, change ₹20                  |
| TC-PAY-EP-02 | V-DIG  | ₹80 | CARD ₹80      | Paid, change ₹0                   |
| TC-PAY-EP-03 | V-DIG  | ₹80 | UPI ₹80       | Paid, change ₹0                   |
| TC-PAY-EP-04 | I-DIG  | ₹80 | CARD ₹100     | Rejected: "Exact amount required" |
| TC-PAY-EP-05 | I-NULL | ₹80 | method `null` | Rejected                          |


