# Virtual Museum Management System

A desktop app for managing a museum's collection and exhibitions, built with Java Swing and MySQL.

Users log in with a role and get a different screen depending on it:

- **Curator**: add, edit and delete artifacts and exhibitions, search and filter the tables.
- **Admin**: a read-only reporting dashboard with summary numbers (total revenue, ongoing restorations, registered users, public collections) and three reports: exhibition revenue, restoration costs and collection performance. Reports can be exported to CSV.

![Admin dashboard](docs/admin-dashboard.png)

![Curator view](docs/curator-artifacts.png)

Passwords are stored as salted PBKDF2-SHA256 hashes (`org.museum.security.PasswordHasher`, JDK only, no extra library). To add a user, generate a hash with `java org.museum.security.PasswordHasher <password>` and put it in `password_hash`.

The charts are drawn with Java2D, so there is no charting library. Database calls run in `SwingWorker`s so the UI doesn't freeze while a report is loading. Money columns were sorting as text (1,000.50 before 200), so the tables use a custom comparator that parses the numbers first.

## Database

MySQL 8, 8 tables: `user`, `artist`, `artifact`, `collection`, `exhibition`, `exhibition_artifact`, `ticket`, `restoration`. Foreign keys use `ON DELETE CASCADE`, and the artifact–exhibition many-to-many relation goes through `exhibition_artifact`.

The report queries are the more interesting part, e.g. net revenue per exhibition (ticket income minus refunds) and the latest restoration status of each artifact. They're in [`ReportQueries.java`](main/java/org/museum/dao/ReportQueries.java).

`database/museum_database.sql` creates the tables and fills them with test data (20 artifacts, 6 exhibitions, 17 users...). The diagrams are in `docs/`:

![E/R diagram](docs/er-diagram.png)

## Project structure

```
main/java/
  Main.java
  DatabaseConnection.java
  org/museum/
    dao/     database access (one class per table + reports)
    model/   Artifact, Exhibition, User
    security/  password hashing
    ui/      Swing frames and panels
main/resources/
  db.properties.example
database/
  museum_database.sql
```

## Running it

You need Java 17+ and MySQL 8, plus the MySQL Connector/J jar on the classpath.

1. Create a `museum_db` schema and import `database/museum_database.sql` into it (in Workbench: Server > Data Import > Import from Self-Contained File).
2. Copy `main/resources/db.properties.example` to `db.properties` in the same folder and fill in your MySQL username and password.
3. Run `Main.java` from your IDE and log in with one of the users in the `user` table, e.g. `admin_eleanor` (admin) or `curator_sophia` (curator). All test users have the password `museum123`.
