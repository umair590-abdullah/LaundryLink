# Suggested file ownership

The exact roster/assignment was not present in the files available to this workspace, so this is a suggested split for team confirmation. Keep the shared base frozen while each contributor implements only their assigned use cases; do not create duplicate model, DAO, controller, or dashboard classes.

## Shared base

Shared by all contributors: `pom.xml`, `src/main/resources/app.properties`, `src/main/resources/db/schema.sql`, `src/main/java/com/laundrylink/ui/LaundryLinkApp.java`, `src/main/java/com/laundrylink/ui/common/**`, `src/main/java/com/laundrylink/bl/model/**`, `src/main/java/com/laundrylink/bl/exception/**`, `src/main/java/com/laundrylink/db/**`, `src/main/resources/styles/**`, and this project's README/design guide.

Coordinate any changes to these shared files before merging use cases.

## Suggested use-case groups

| Contributor placeholder | Use cases | Existing screen/controller starting points |
| --- | --- | --- |
| Faris | UC1–UC6: customer registration, place order, track order, cancel order, feedback, payment | `ui/customer/**`, `bl/controller/RegistrationController`, `OrderController`, `TrackingController`, `CancellationController`, `FeedbackController`, `PaymentController` |
| Umair | UC7–UC12: receive items, assign services, daily orders, inventory, reports, customer records | `ui/staff/**`, `ui/admin/**`, matching controller classes under `bl/controller` |

The table is a proposal only because the supplied materials did not provide a verified roster. Reassign these rows to the actual team members as needed.
