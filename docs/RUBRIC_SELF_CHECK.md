# Rubric self-check

These are honest student estimates from the current code and recorded checks, not instructor grades. Maximum scores and levels follow `SDA_Project_Rubric.pdf`.

| Rubric criterion | Max | Self level / estimate | Proof | Still missing / reason for estimate |
| --- | ---: | --- | --- | --- |
| User Interface | 10 | Good — 7 | JavaFX screens for all three roles; all 11 role screens were constructed and all menu actions opened without exception (`TEST_REPORT.md`). | Programmatic view build is verified, but no manual screenshot-level visual review. |
| Business Logic Layer Functionality | 15 | Excellent — 15 | Controllers exercise UC1–UC12; real database journey and validation edge cases are recorded in `TEST_REPORT.md`. Build succeeds. | Demo integrations are intentionally fake; no permanent automated test suite. |
| OOP principles in Business Logic | 15 | Excellent — 15 | `User` inheritance; private model state; `PaymentProcessor`, `NotificationService`, `ReportExporter` abstractions and implementations; see `DESIGN_CODE_MAP.md`. | Some older classes can still be improved; avoid claiming this is production architecture. |
| Database | 10 | Excellent — 10 | MySQL schema, DAOs, prepared statements, transactional writes, input validation, and persistence-after-restart checks; `TEST_REPORT.md`. | MySQL-specific schema, local demo credentials and no production deployment/backups. |
| Architecture & Integration between UI, BL and DB | 10 | Excellent — 10 | Separate `ui`, `bl`, `db` packages; screens delegate to controllers and DAOs; real MySQL workflows passed. See `CODE_GUIDE_BASE.md`. | Some report exporters and app initialization support are outside the core three packages, as expected. |
| Use Cases | 10 | Excellent — 10 | UC1–UC12 screen/controller paths and tests in `CODE_GUIDE_FARIS.md`, `CODE_GUIDE_UC7_UC12.md`, and `TEST_REPORT.md`. | Availability depends on local database/demo data; gateways are simulated. |
| Consistency between design and code | 10 | Good — 7 | `DESIGN_CODE_MAP.md` maps domain classes, associations, each UC, sequence-message families, patterns and differences. | SQL Server in Deliverable 1 conflicts with MySQL setup; RefundController and browser-download differences remain; nullable links/minimum child count differ. |
| Design Patterns (GRASP & GoF) | 10 | Good — 7 | Controller, Information Expert, Creator, Low Coupling, High Cohesion, Protected Variations, Singleton, Factory and Strategy are mapped in `DESIGN_CODE_MAP.md`. | Some patterns are light classroom implementations; report exporter selection is a format map rather than a named Factory class. |
| Documentation | 10 | Good — 7 | README, assumptions, code guides, progress, test report, design map, known issues and demo script are present. Original design PDFs and models remain in `docs/`. | This self-check and demo script are new supporting docs; they do not replace any instructor-required deliverable template or readable model pages. Review instructor format before submission. |

**Estimated total: 78 / 100.** The rubric also says all assigned use cases and a running application are part of completeness; UC1–UC12 and app startup are verified. Individual marking still applies.
