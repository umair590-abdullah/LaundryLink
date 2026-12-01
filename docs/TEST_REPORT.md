# Laundry Link test report

Updated 2026-11-21. Tests used disposable records in the local XAMPP/MariaDB database. The temporary test helpers and generated report files were removed. No QA customer or order rows remained after cleanup.

| Test | Steps | Result | Bug fixed |
| --- | --- | --- | --- |
| Java 21 Maven build | Ran `C:\maven\bin\mvn.cmd -DskipTests package` using Java 21. | Passed after all code changes. | None found in that build. |
| JavaFX views and navigation | Built each role view using a temporary JavaFX smoke harness and fired every dashboard menu action. | Passed: 5 customer, 3 staff, and 3 admin screens opened without exceptions. This verifies view construction and navigation callbacks; it was not a manual visual inspection. | None. |
| Role access | Called staff/admin controller entry points under customer, staff, and admin sessions. | Passed: customer was denied staff/admin actions; staff was denied admin actions. | None. |
| Registration and login | Registered disposable customer; tried wrong password; verified token; logged in. Tried malformed/empty registration. | Passed: invalid inputs rejected, wrong password rejected, verification and login succeeded. | None. |
| Order and payment | Placed order; paid by cash, successful demo card, declined demo card; checked status. | Passed: cash stayed PendingCash until collection; approved demo card became Paid; card ending `0000` declined and remained Unpaid. | None. |
| Cancellation | Cancelled a Pending order and attempted cancellation after Processing. | Passed: Pending cancelled; Processing cancellation was blocked. | None. |
| Receive order | Staff received items with revised quantity, then another staff member attempted the same locked order. | Passed: revised bill saved; competing staff attempt was blocked. | None. |
| Service assignment and handover | Assigned an unavailable service, confirmed OnHold blocked progress, assigned available service, marked Ready, attempted early customer collection, then staff completed handover with cash collection. | Passed: order transitioned through Received, Processing, Ready, Completed; collection was denied until staff handover; PendingCash became Paid. | None. |
| Tracking and feedback | Customer tracked the order across lifecycle states and submitted feedback. | Passed: current state and feedback persisted. | None. |
| Reports | Admin previewed daily report and exported PDF, CSV, and Excel. | Passed: all three files were non-empty and report metadata saved. Excel emitted a Log4j provider warning but completed. | None. |
| Customer records | Admin edited and deactivated a disposable customer; attempted login after deactivation. | Passed: edits persisted and deactivated login was denied. | None. |
| Inventory and audit | Added/restocked disposable inventory and checked transaction and audit rows. | Passed: opening and restock transactions plus audit records were written. | None. |
| Daily orders | Staff searched and filtered current-day orders. | Passed. | None. |
| Invalid form inputs | Exercised empty/wrong login, invalid registration fields, empty feedback/reaction and overlong comment, malformed tracking ID, unknown cancellation order, malformed card, zero received quantity, invalid service time, no-match daily search, zero inventory/restock, reversed report dates, invalid customer email. | Passed: each request was rejected with a validation result; no crash. This was controller-level validation coverage for each implemented form, not automated typing into every control. | None. |
| Database unavailable | Launched while MySQL was stopped. | Passed at startup boundary: app displayed its `Laundry Link - Startup` window rather than crashing. Source configures a clear “Start MySQL in XAMPP” message. Exact screen text was not captured in this pass. | None. |
| Restart persistence | Created verified disposable account and pending order, stopped/restarted app, then queried database. | Passed: customer and order were still present after restart. Disposable data removed afterward. | None. |
| Cleanup | Queried for QA test customers/items and checked `reports/`. | Passed: zero QA customers/items and no generated QA report files remained. | None. |

## Notes

- Payment gateways and email/SMS are classroom simulations, described in `KNOWN_ISSUES.md`.
- No application bug was found in Task 1. A later Task 2 refactor is separately validated and recorded in progress notes.
- The interactive JavaFX screens were constructed and their navigation actions invoked programmatically; screenshot-level visual review was not done.

## Task 2 verification addendum

- Staff-to-order relationship: created a disposable order, received it as `staff1`, queried `order_staff`, and confirmed exactly one row linking the staff member and order. Test order/items/link were deleted afterward.
- Payment-strategy change and typed DAO exception handling: `mvn -DskipTests package` with Java 21 completed with `BUILD SUCCESS` after these edits.
- Final source search found no `instanceof` occurrences. Schema discovery branches on resource URL protocol; business payment selection and validation are polymorphic.
- Final launch check: started `mvn javafx:run` with Java 21 after the final package build; Maven reached the JavaFX run goal without compilation or startup errors. The app had already been observed showing `Laundry Link - Sign in` with MySQL running in the prior UI check. The process was stopped cleanly after confirming launch.
- After replacing the remaining resource check with URL protocol dispatch, the production-source search returned no `instanceof` occurrences. A final Java 21 package and `mvn javafx:run` launch both succeeded; the app was stopped cleanly after confirming launch.

- Payment strategy check: direct validation calls confirmed all four strategies accepted valid fields and card, wallet and bank strategies rejected malformed fields. The first check used an overlong sample IBAN, so the test input was corrected to the documented 24-character pattern (`PK` + 2 digits + 20 alphanumeric characters); app validation was correct.
