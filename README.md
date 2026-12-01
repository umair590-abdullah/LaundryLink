# Laundry Link

Laundry Link is a beginner-friendly JavaFX desktop app built with Java 21, Maven and MySQL/MariaDB through XAMPP. It contains the UI, business logic, and database layers and demo flows for UC1–UC12. Email, SMS and payment providers are classroom simulations.

## Requirements

- Java 21 JDK
- Maven 3.10 or newer (`mvn` available in Windows Path)
- XAMPP with MySQL/MariaDB

Apache is not needed. Start MySQL from XAMPP Control Panel before launching the app. The default database settings are in `src/main/resources/app.properties` (localhost port 3306, database `laundrylink`, demo user `root` with an empty password). Change that one file if your local MySQL account is different.

## First run

Open PowerShell in this project folder and run:

```powershell
mvn javafx:run
```

On first launch the app creates the `laundrylink` database, applies the schema scripts and seeds demo accounts/services when the tables are empty. Sign in using one of the demo logins below.

For a double-click launch, run `run.bat` in File Explorer. It uses the project folder as its working directory and calls Maven from Path.

## Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Customer | `ali@laundrylink.com` | `Customer@123` |
| Customer | `sara@laundrylink.com` | `Customer@123` |
| Staff | `staff1@laundrylink.com` | `Staff@123` |
| Staff | `staff2@laundrylink.com` | `Staff@123` |
| Administrator | `admin@laundrylink.com` | `Admin@123` |

These public demo passwords are only for the local project database. The seeded pending-verification and inactive customer examples cannot sign in.

## Build

```powershell
mvn clean package
```

## Reset demo data

```powershell
mvn javafx:run -Dapp.args=--reset
```

Reset deletes all Laundry Link application records in the configured database before reseeding. Do not run it if that database contains records you need.

## Project map

- `src/main/java/com/laundrylink/ui`: JavaFX entry point, login, dashboards and role screens.
- `src/main/java/com/laundrylink/bl`: models, controllers, validation, payment/notification/report contracts and demo implementations.
- `src/main/java/com/laundrylink/db`: connection config, schema initializer and JDBC DAOs.
- `src/main/resources/app.properties`: single database URL, username, password and payment availability config.
- `src/main/resources/db/schema*.sql`: schema definitions and incremental schema additions.
- `docs/PROGRESS.md`: work and verification status.
- `docs/TEST_REPORT.md`: GUI, controller and database verification evidence.
- `docs/DESIGN_CODE_MAP.md`: design document to code map.
- `docs/KNOWN_ISSUES.md`: current demo limitations.
- `docs/DEMO_SCRIPT.md`: two-presenter walkthrough and viva practice.
- `docs/RUBRIC_SELF_CHECK.md`: honest rubric estimate.
