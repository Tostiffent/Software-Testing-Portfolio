# 07 — Screenshots (Evidence)

## Application under test

**01 – Console app demo, part 1:** a car (member) and an EV enter. The EV number is typed in lower case with spaces and is accepted and normalised (DEF-001 fixed). The same car typed as `KA 01 AB 1234` is refused as a duplicate (DEF-004 fixed). A reservation is made, and after the clock is advanced it expires (30-minute hold).
![Console demo part 1](01_console_app_demo_part1.png)

**02 – Console app demo, part 2:** the car exits after 2 h 15 min. The fee is ₹108 (3 started hours × ₹40 = ₹120, minus 10 % member discount). It pays the exact amount by UPI (DEF-006 fixed), and a second payment is refused. Slot C3 is put out of service.
![Console demo part 2](02_console_app_demo_part2.png)

**03 – Git history:** commits show each stage: plan → design → tests → cycle 1 → defects → one fix per defect → regression cycles → mutation-driven improvements.
![Git history](03_git_commit_history.png)

## Test execution

**04 – JUnit HTML report (final cycle):** 124 tests, 0 failures, 100 % success.
![JUnit report](04_junit_html_report.png)

**05 – Cycle 1 on v1.0:** 117 run, 25 failed. Each failure message shows the test case ID, expected value and actual value.
![Cycle 1](05_cycle1_test_run_25_failures.png)

**06 – Cycle 2 on v1.1:** after the 7 fixes, only TC-FEE-05 fails. This is the masked defect DEF-008, which DEF-002 had hidden.
![Cycle 2](06_cycle2_masked_defect_DEF-008.png)

**07 – Cycle 4 (final) on v1.2:** 124/124 pass, BUILD SUCCESS, JaCoCo report generated.
![Cycle 4](07_cycle4_final_all_124_pass.png)

## Coverage (JaCoCo)

**08 – Coverage overview:** 93 % instructions, 84 % branches, 297 lines with 13 missed (95.6 %).
![JaCoCo overview](08_jacoco_coverage_overview.png)

**09 – Line coverage of `FeeCalculator`:** green = executed by tests, yellow = branch partly covered. The fixed lines for DEF-002, DEF-005 and DEF-008 are visible.
![JaCoCo FeeCalculator](09_jacoco_FeeCalculator_line_coverage.png)

## Mutation testing (PIT)

**10 – Mutation score before and after improving the tests:** 84 % → 98 %.
![PIT terminal](10_pit_mutation_score_round1_vs_round2.png)

**11 – PIT report, round 1** (117 tests)
![PIT round 1](11_pit_round1_report.png)

**12 – PIT report, round 2** (124 tests)
![PIT round 2](12_pit_round2_report.png)

**13 – Round 1 mutants in `ParkingLot`:** red lines are mutants that survived or were never executed: line 73 (`ensureNotInside` removed), line 107 (`isInside` negated) and line 116 (history list). These led to TC-RST-08, TC-UC-14 and TC-UC-17.
![PIT surviving mutants](13_pit_round1_surviving_mutants_ParkingLot.png)

## GitHub

**14 – Public repository on GitHub:** recommended folder structure, CI badge "passing", 30+ commits.
![GitHub repository](14_github_repository.png)

**15 – GitHub Actions CI run:** `mvn verify` (124 tests + JaCoCo) and PIT mutation testing ran on GitHub's servers and passed. Reports are uploaded as a build artifact.
![GitHub Actions](15_github_actions_ci_passed.png)
