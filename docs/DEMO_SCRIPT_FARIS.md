# Faris demo script: UC1–UC6 in about 3 minutes

Use XAMPP with MySQL running. Start the app with `mvn javafx:run`. Do not use real phone, CNIC, password, card, wallet or bank details: all gateways in this project are demos.

## 1. Register and verify (about 35 seconds)

At the sign-in page choose **Create customer account** and enter:

- Name: `Aisha Demo`
- Phone: `03009998877`
- Email: `aisha.demo@laundrylink.com`
- CNIC: `3520212345671`
- Password and confirmation: `Laundry123`

Press **Create account**. Point out that the account is Pending verification and the fake verification link appears. Press **Open verification link**; the status becomes Active. Press **Go to sign in**.

To show validation quickly, try password `weak`, then the registered email again. The screen explains the password rule and offers sign-in for the duplicate. Use a new email/phone/CNIC if you repeat registration.

## 2. Place and track an order (about 55 seconds)

Sign in with the seeded customer account `ali@laundrylink.com` / `Customer@123`.

1. Open **Place order**. Choose **Wash**, item type `Shirt`, quantity `2`, and instructions `Demo order`.
2. Press **Add item**, **Review order**, then **Confirm order**. The screen shows a new ID, total and two-day target, then opens payment for this order.
3. Note the generated ID shown on screen. Open **Track order** and enter that ID (for example `LL-1008` if the demo database has only the original seed orders). Status, payment state, line items and bill are shown.

## 3. Payment, cancellation and feedback (about 75 seconds)

1. In the order's payment screen select **Card**. Use demo number `4242424242424242`, expiry `12/30`, CVV `123`; press **Confirm payment**. The demo provider returns a transaction ID and Paid state.
2. Open **Cancel order**, select that new Pending order and review the refund note. Press **Cancel selected order**, then **Yes**. It becomes Cancelled and Refund pending.
3. Open **Submit feedback**. Select the seeded completed order without a review (usually `LL-1006` for the initial seed set), choose `Happy`, enter `Good demo service`, and press **Submit feedback**.
4. If time allows, open **Make payment** and choose an Unpaid order. For a successful demo without charging money, choose **Pay later** or **Cash on delivery**.

## Failure paths to demonstrate

- Registration: leave a field blank, enter phone `123`, CNIC with 12 digits, or password `weak`.
- Order: press **Review order** with an empty cart; try quantity `0`; try an unavailable service if one appears in the service list; press **Cancel draft** and see that no order is created.
- Tracking: enter `abc` (bad format) and then a real order ID owned by Sara while signed in as Ali (not found).
- Cancellation: select a Completed order (cancellation is refused); select No on the confirmation dialog (status remains unchanged).
- Feedback: leave the reaction blank or paste more than 250 characters; an order with existing feedback is not listed.
- Payment: use card `4242424242420000` for a decline or `4242424242429999` for the simulated unavailable gateway; the order stays unpaid. To test disabled methods, add `CARD` to `payment.unavailable-methods` in `app.properties`, restart, then select Card. Restore the file afterward.

## Five likely viva questions

1. **Why do we have a controller and a DAO?** The controller checks the use-case rules; the DAO owns SQL. Screens do not know database details.
2. **How does order placement avoid a half-saved order?** The order and its item rows are inserted in one transaction. Any error causes rollback.
3. **How do you stop one customer seeing another customer's order?** Every order lookup and write uses both the order ID and the customer ID from the signed-in `AppSession`.
4. **Where is polymorphism used for payments?** Every provider implements `PaymentProcessor`; the factory returns one strategy and the controller calls `processPayment()` through that interface.
5. **What happens to card details?** They are validated and passed only to the fake provider. The payment DAO stores amount, method, status, transaction ID and date, never the card number/CVV.

