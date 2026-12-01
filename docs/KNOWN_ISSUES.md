# Known issues and demo limits

- **Payments are fake.** Card, Easypaisa and bank transfer use local demonstration strategies; no money is charged or transferred. Card endings `0000` and `9999` trigger a demo decline and gateway unavailable response.
- **Email and SMS are fake.** Notifications print locally. Registration verification uses an in-app simulated link; the token is kept in memory and is lost when the application restarts.
- **Local database only.** The sample setup expects MySQL/MariaDB on localhost. The SQL schema is MySQL syntax, not SQL Server compatible as Deliverable 1 originally described.
- **Demo credentials are public.** Seed accounts and passwords are for classroom use only. Do not use them or the empty-root-password setup for real customer data.
- **Single-machine demonstration.** The app is designed for the local project database. It has no deployment, hosted service, backup, or production monitoring setup.
- **Reports save to disk.** PDF, CSV and Excel files go to the relative `reports/` folder; there is no browser download.
- **Locks are simple.** The receive-order lock is reclaimed after 15 minutes. Customer-record edit locks do not currently expire automatically.
- **No automated test suite is committed.** Verification was run with temporary smoke helpers and real local MySQL; see `TEST_REPORT.md`. The helper files and QA records were removed.
- **Excel logging notice.** The verified Excel export succeeded, but Apache POI printed a Log4j provider warning in the console.
