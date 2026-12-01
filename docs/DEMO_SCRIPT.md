# 10-minute Laundry Link demo script

Use the seeded database before the presentation. Start XAMPP MySQL, then run `mvn javafx:run` (or double-click `run.bat`). The screens show role dashboards after sign-in. The exact seeded demo logins are in `README.md`.

## Faris — base and UC1–UC6 (0:00–5:00)

| Time | What to show and say | Inputs / expected result |
| --- | --- | --- |
| 0:00–0:35 | Introduce the app as a JavaFX desktop app with Java 21, Maven and MySQL. Show the login window. | Sign in as `ali@laundrylink.com` / `Customer@123`. Customer dashboard appears. |
| 0:35–1:15 | Explain the three layers. Point to `ui`, `bl`, `db` packages. Show one path: screen -> controller -> DAO -> MySQL. | In IDE open `PlaceOrderScreen`, `OrderController`, `CustomerOrderDAO`. Say: “The screen handles buttons, controller checks rules, DAO runs SQL.” |
| 1:15–1:55 | UC1 registration and verification. For a quick reliable demo, show the register screen; avoid making a duplicate seeded account. | Optional live test: register `Laundry Demo` / `03001234567` / `laundry.demo@example.com` / CNIC `3520212345671` / password `Laundry@123`. Click the simulated verification link from the success message; expect verified. Remove account afterward if practical. |
| 1:55–2:35 | UC2 place order. | Select an available service, item type `Shirt`, quantity `2`, add item, review then confirm. Expect generated `LL-####`, Pending, Unpaid, and payment screen. |
| 2:35–3:05 | UC3 track. | Enter the displayed `LL-####`; expect status, items and bill. |
| 3:05–3:35 | UC4 cancellation rule. | Show a Pending order and cancellation confirmation. For contrast, use an order in Processing; expect cancellation denied. Avoid cancelling a shared seeded order. |
| 3:35–4:10 | UC5 feedback. | Sign in as Ali and select a completed order without feedback. Choose `HAPPY`, comment `Good service`; expect saved confirmation. |
| 4:10–5:00 | UC6 payment extensions. | For a disposable unpaid order, demo cash (PendingCash), card decline `4242424242420000`, then success with `4242424242424242`, a future expiry such as `12/30`, CVV `123`. Explain these are simulations and no money moves. |

## Umair — UC7–UC12 (5:00–9:20)

| Time | What to show and say | Inputs / expected result |
| --- | --- | --- |
| 5:00–5:25 | Sign out and show Staff dashboard. Explain role-specific menus. | Sign in as `staff1@laundrylink.com` / `Staff@123`. |
| 5:25–6:10 | UC7 receive items. | Open Receive Items; choose a Pending order; compare actual quantities. Change a shirt quantity to `1` when ordered as `2`, approve revised bill, confirm reception. Expect Received. A second staff session cannot lock the same order at the same time. |
| 6:10–6:55 | UC8 assign and complete. | Open Assign Services; choose Received order, item, available service and staff; choose equipment if available; confirm Processing. Mark Ready. Show that customer collection is not allowed until staff handover. |
| 6:55–7:15 | UC9 daily orders. | Open Daily Orders; filter by status and search by customer or `LL-####`. Expect current, due and overdue orders with refresh. |
| 7:15–7:35 | Show handover. | In Assign Services select Ready order and hand over. For a PendingCash order, record cash; expect Completed and Paid. |
| 7:35–8:00 | Sign out, show Admin dashboard and UC10 inventory. | Sign in `admin@laundrylink.com` / `Admin@123`. Add/restock a disposable item with quantity `5`, unit cost `100`, threshold `2`; expect stock transaction and audit record. |
| 8:00–8:35 | UC11 reports. | Select Daily Orders, choose a date range including today, preview, export CSV. Explain PDF and Excel are also available and saved in `reports/`. |
| 8:35–9:00 | UC12 customer management. | Search `ali@laundrylink.com`, show profile/history. Do not deactivate seeded Ali in the live demo; explain edit/deactivate on a disposable account. |
| 9:00–9:20 | Explain design patterns. | Show `PaymentProcessorFactory`, `PaymentProcessor`, `StripePayment` and `CashPayment`; explain Factory chooses a Strategy. Point to `Order.calculateTotal()` as Information Expert and each controller as GRASP Controller. |

## 10 likely viva questions

1. **Why use three layers?** UI shows screens, BL checks rules, DB layer stores and loads data.
2. **What does a controller do?** It receives a screen action and coordinates validation and database work.
3. **What is a DAO?** A class that keeps SQL/database work in one place.
4. **Where is inheritance used?** Customer, Staff and Admin extend the abstract User class.
5. **What is polymorphism here?** The app calls the same payment interface while different payment strategies do the work.
6. **What does the Factory do?** `PaymentProcessorFactory` picks the payment strategy for a selected method.
7. **What is an Information Expert?** A class with the needed data does the related job; Order owns items and calculates the bill.
8. **Why use a database transaction?** Related writes either all save together or roll back together.
9. **Are card payments real?** No. They are local demo responses; no card data is charged or saved.
10. **What happens if MySQL is stopped?** Startup shows a message asking the user to start MySQL in XAMPP.

## Presenter notes

Use a disposable order/customer for actions that change or delete data. Avoid `--reset` during presentation because it deletes application records. The seeded logins and known demo limitations are in `README.md` and `KNOWN_ISSUES.md`.
