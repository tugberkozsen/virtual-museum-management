# Virtual Museum Management System

A desktop app for managing a museum's collection and exhibitions. Built with Java Swing and MySQL.

Users log in with a role and get a different screen depending on it:

- **Curator**: add, edit and delete artifacts, plan exhibitions (dates, capacity), search and filter the tables.
- **Admin**: a reporting dashboard with summary numbers (total revenue, ongoing restorations, active users, public collections) and three reports: exhibition revenue, restoration costs and collection performance. Reports can be exported to CSV.

The charts are drawn with Java2D, so there is no charting library. Database calls run in `SwingWorker`s so the UI doesn't freeze while a report is loading.

## Database

MySQL 8, 8 tables: `User`, `Artist`, `Artifact`, `Collection`, `Exhibition`, `Exhibition_Artifact`, `Ticket`, `Restoration`.

The report queries are the more interesting part, e.g. net revenue per exhibition (ticket income minus costs) and the latest restoration status of each artifact. They're in [`ReportQueries.java`](main/java/org/museum/dao/ReportQueries.java).

I tested it with a cleaned subset of the MoMA open collection data (around 15k artists and 130k artworks).

## Project structure

```
main/java/
  Main.java
  DatabaseConnection.java
  org/museum/
    dao/     database access (one class per table + reports)
    model/   Artifact, Exhibition, User
    ui/      Swing frames and panels
main/resources/
  db.properties.example
```

## Running it

You need Java 17+ and MySQL 8, plus the MySQL Connector/J jar on the classpath.

1. Create the `museum_db` database and import `museum_db_backup.sql`.
2. Copy `main/resources/db.properties.example` to `db.properties` in the same folder and fill in your MySQL username and password.
3. Run `Main.java` from your IDE.
