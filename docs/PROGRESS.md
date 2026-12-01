# Project progress

Updated 2026-11-21.

## Task 1 — GUI and end-to-end test: complete

The project was built with Java 21 and Maven. The JavaFX smoke harness constructed all 11 role screens and fired each dashboard menu action successfully. Controller authorization denied customer access to staff/admin functions and staff access to admin functions. Real-MySQL controller journeys covered registration, verification, login, order/payment, staff receiving and service assignment, lifecycle tracking, feedback, reports, customer management, inventory/audit, daily orders, invalid inputs, cancellation rules, competing staff locks, database-offline startup, and restart persistence. Disposable test data and report files were removed. Full evidence is in `docs/TEST_REPORT.md`.

Limit: screen views and navigation were programmatically exercised; manual screenshot-level visual QA was not done. Excel export completed with a Log4j provider warning.

## Task 2 — Design-code map: complete

Created the complete design map. The `order_staff` association is recorded transactionally on receive and assignment and was verified against MySQL. Payment details validate through strategy polymorphism; mixed exception catches are typed, and there are no production `instanceof` occurrences. Java 21 package and JavaFX launch checks pass.

## Task 3 — Final package: complete

## Task 4 — Presentation help: complete

## Build/run status

The most recent verified app launch reached the JavaFX run goal while MySQL was running and displayed `Laundry Link - Sign in` in the earlier screen check. The final Java 21 package and launch checks pass.

## Task 2 — Design-code map: complete

Created `docs/DESIGN_CODE_MAP.md` with all 16 domain classes, UML associations/multiplicities and database evidence, all 12 screen/controller/DAO paths, SSD and sequence-message method families, GRASP/GoF patterns, OOP examples, and documented diagram/code differences. Fixed the missing Staff–Order join writes in `StaffUseCaseDAO`; a disposable receive-order integration check confirmed the `order_staff` row was saved and then cleaned up. Replaced business payment-type validation branches with polymorphic validation/reference methods on `PaymentProcessor`. Replaced mixed exception-type `instanceof` handling with typed catch blocks. Java 21 Maven package succeeds. `DatabaseInitializer` selects schema resources by URL protocol; production code has no `instanceof` usage.

## Task 3 — Final package: complete

Updated `README.md` with XAMPP/MySQL, Java 21, Maven setup, run/build/reset commands, demo logins and project map. Added `run.bat` using `%~dp0` relative working-directory setup and Maven PATH lookup. Added `docs/KNOWN_ISSUES.md` covering simulated payments/notifications, local reports, demo credentials and lock limits.

## Task 4 — Presentation help: complete

Added `docs/DEMO_SCRIPT.md`: ten-minute Faris/Umair order, exact demo logins and example inputs, use-case extension prompts, three-layer/OOP/pattern explanation, and ten short viva answers. Added `docs/RUBRIC_SELF_CHECK.md` with one row for every rubric criterion, an honest level/estimate, evidence and remaining gaps.

## Final verification

- Java 21 Maven build after all code changes: **BUILD SUCCESS**.
- `mvn javafx:run` remains the run command. It was launched successfully in this project earlier with MySQL running and displayed `Laundry Link - Sign in`; the end-to-end run plus the latest association check used the live DB.
- Final report and all requested checklist docs are present. See `TEST_REPORT.md` for coverage and limits.


- Final verification after the full checklist: `mvn -DskipTests package` succeeded; `mvn javafx:run` reached the JavaFX run goal without compile/startup errors. Temporary diagram renders and test helper files were removed.


- Final code review removed the remaining `instanceof` use from `DatabaseInitializer`; schema discovery now branches on `jar` versus `file` URL protocol. Production Java source search is clear.

- Direct validation checks passed for all payment strategies: valid details accepted; malformed card, wallet and bank fields rejected. The initial test string for the bank reference was longer than the configured format and was corrected; no application change was needed.
- SD alignment UC1 — done: reviewed SSD/detail messages and fragments, mapped code paths, and recorded intentional local verification behavior; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC2 — done: reviewed SSD/detail messages and fragments, mapped order and payment handoff; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC3 — done: reviewed SSD/detail messages and fragments, recorded customer-scoped DAO lookup; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC4 — done: reviewed SSD/detail messages and fragments, documented atomic cancellation/refund boundary; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC5 — done: reviewed SSD/detail messages and fragments, mapped feedback validation and persistence; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC6 — done: reviewed SSD/detail messages and fragments, documented simulated payment strategies; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC7 — done: reviewed SSD/detail messages and fragments, noted staff-side revised-bill approval difference; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC8 — done: reviewed SSD/detail messages and fragments, mapped assignment/resource/handover routes; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC9 — done: reviewed SSD/detail messages and fragments, mapped filters, overdue display and 60-second loop; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC10 — done: reviewed SSD/detail messages and fragments, mapped inventory/audit transaction; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC11 — done: reviewed SSD/detail messages and fragments, documented local export and date/row bounds; code unchanged. Runtime check: MySQL port unavailable.
- SD alignment UC12 — done: reviewed SSD/detail messages and fragments, mapped search/profile/edit/deactivate paths; code unchanged. Runtime check: MySQL port unavailable.
