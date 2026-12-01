# 4. State Transition Testing

**Idea:** model the component as a finite-state machine, then test every **valid** transition (does it reach the right state?) and every **invalid** transition (is it rejected without changing state?).

---

## 4.1 Parking slot life cycle (Requirement R3)

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE
    AVAILABLE --> RESERVED : reserve()
    AVAILABLE --> OCCUPIED : occupy()
    AVAILABLE --> OUT_OF_SERVICE : markOutOfService()
    RESERVED --> OCCUPIED : occupy()
    RESERVED --> AVAILABLE : release()
    OCCUPIED --> AVAILABLE : release()
    OUT_OF_SERVICE --> AVAILABLE : restore()
```

### State transition table

✔ = valid (resulting state shown) ✖ = invalid (must throw `IllegalStateException`, state unchanged)

| Current state ↓ / Event → | reserve | occupy | release | markOutOfService | restore |
|---|---|---|---|---|---|
| **AVAILABLE** | ✔ RESERVED | ✔ OCCUPIED | ✖ | ✔ OUT_OF_SERVICE | ✖ |
| **RESERVED** | ✖ | ✔ OCCUPIED | ✔ AVAILABLE | ✖ | ✖ |
| **OCCUPIED** | ✖ | ✖ | ✔ AVAILABLE | ✖ | ✖ |
| **OUT_OF_SERVICE** | ✖ | ✖ | ✖ | ✖ | ✔ AVAILABLE |

7 valid transitions + 13 invalid transitions = **20 test cases (full transition-pair coverage).**

### Test cases

| TC ID | Start state | Event | Expected |
|-------|-------------|-------|----------|
| TC-ST-01 | AVAILABLE | reserve | RESERVED |
| TC-ST-02 | AVAILABLE | occupy | OCCUPIED |
| TC-ST-03 | AVAILABLE | release | Rejected, stays AVAILABLE |
| TC-ST-04 | AVAILABLE | markOutOfService | OUT_OF_SERVICE |
| TC-ST-05 | AVAILABLE | restore | Rejected, stays AVAILABLE |
| TC-ST-06 | RESERVED | reserve | Rejected, stays RESERVED |
| TC-ST-07 | RESERVED | occupy | OCCUPIED |
| TC-ST-08 | RESERVED | release | AVAILABLE |
| TC-ST-09 | RESERVED | markOutOfService | Rejected, stays RESERVED |
| TC-ST-10 | RESERVED | restore | Rejected, stays RESERVED |
| TC-ST-11 | OCCUPIED | reserve | Rejected, stays OCCUPIED |
| TC-ST-12 | OCCUPIED | occupy | Rejected, stays OCCUPIED |
| TC-ST-13 | OCCUPIED | release | AVAILABLE |
| TC-ST-14 | OCCUPIED | markOutOfService | Rejected, stays OCCUPIED |
| TC-ST-15 | OCCUPIED | restore | Rejected, stays OCCUPIED |
| TC-ST-16 | OUT_OF_SERVICE | reserve | Rejected, stays OUT_OF_SERVICE |
| TC-ST-17 | OUT_OF_SERVICE | occupy | Rejected, stays OUT_OF_SERVICE |
| TC-ST-18 | OUT_OF_SERVICE | release | Rejected, stays OUT_OF_SERVICE |
| TC-ST-19 | OUT_OF_SERVICE | markOutOfService | Rejected, stays OUT_OF_SERVICE |
| TC-ST-20 | OUT_OF_SERVICE | restore | AVAILABLE |
| TC-ST-21 | Full cycle | reserve → occupy → release → markOutOfService → restore | Ends AVAILABLE |
| TC-ST-22 | Only slot OUT_OF_SERVICE | Car enters via ParkingLot | `ParkingFullException` (maintenance slot never allocated) |

---

## 4.2 Reservation life cycle (Requirement R12)

```mermaid
stateDiagram-v2
    [*] --> ACTIVE : reserve()
    ACTIVE --> CHECKED_IN : checkIn() within 30 min
    ACTIVE --> CANCELLED : cancel()
    ACTIVE --> EXPIRED : checkIn() after 30 min / expireOverdue()
    CHECKED_IN --> [*]
    CANCELLED --> [*]
    EXPIRED --> [*]
```

| TC ID | Start state | Event | Expected |
|-------|-------------|-------|----------|
| TC-RST-01 | – | reserve | ACTIVE, slot RESERVED |
| TC-RST-02 | ACTIVE | checkIn (on time) | CHECKED_IN, slot OCCUPIED |
| TC-RST-03 | ACTIVE | cancel | CANCELLED, slot AVAILABLE |
| TC-RST-04 | CHECKED_IN | checkIn again | Rejected |
| TC-RST-05 | CANCELLED | checkIn | Rejected |
| TC-RST-06 | EXPIRED | cancel | Rejected |
| TC-RST-07 | ACTIVE | reserve when no slot free | `ParkingFullException` |
| TC-RST-08 ★ | ACTIVE (vehicle already parked elsewhere) | checkIn | Rejected "already inside"; reservation stays ACTIVE, slot stays RESERVED |

★ Added after mutation-testing analysis: removing the "already inside" check from reservation check-in was not detected by the original suite.
