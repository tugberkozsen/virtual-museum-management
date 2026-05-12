🏛️ Virtual Museum Management System
A robust, multi-tier desktop application built with Java (Swing) and MySQL, designed to manage museum collections, exhibitions, and complex analytical reporting. This project demonstrates high-level software architecture, asynchronous data handling, and relational database management.

🚀 Key Features
👨‍💼 Curator Workspace (Operational)
Artifact Management: Full CRUD operations for museum pieces (Paintings, Sculptures, etc.) with condition tracking and estimated value management.

Exhibition Planning: Create and schedule exhibitions with automated duration calculation and capacity validation.

Smart Data Handling: Advanced sorting algorithms for numerical data (IDs, Years, Prices) that handle different locale formats (US/EU).

Live Search & Filtering: Instant keyword search and status-based filtering using TableRowSorter.

📊 Admin Dashboard (Business Intelligence)
Strategic Analytics: Real-time tracking of Total Revenue, Active Restorations, and Portfolio Values.

Data Visualization: Custom-built Java2D Bar Charts (zero external library dependency) for visual reporting.

Complex SQL Reporting: Implementation of multi-table JOINs and GROUP BY aggregations to calculate Net Revenue and Collection Performance.

Professional CSV Export: Export analytical reports to CSV with UTF-8 BOM support for perfect Excel compatibility.

🛠️ Tech Stack & Architecture
Language: Java 17+

UI Framework: Java Swing / AWT (Custom rendering & Java2D)

Database: MySQL 8.0+

Architecture: Layered Architecture with DAO (Data Access Object) Pattern.

Concurrency: SwingWorker implementation for asynchronous database I/O, ensuring a "freeze-free" user experience.

📂 Dataset Integration
This project is tested and compatible with the MoMA (Museum of Modern Art) open-source dataset.

Includes a cleaned subset of 15,000+ artists and 130,000+ artworks.

Optimized SQL import scripts provided in the repository.

⚙️ Installation & Setup
Database Setup:

Execute the museum_db_backup.sql script in your MySQL Workbench to create the schema and tables.

Configuration:

Update your database credentials in the DatabaseConnection.java or db.properties file.

Run:

Compile and run Main.java.

📊 Database Complexity & SQL Highlights
The system utilizes advanced relational database concepts:

Foreign Key Constraints: Strict data integrity using ON DELETE CASCADE.

Analytical Queries: Optimized queries for calculating "Net Revenue" by joining ticket sales, exhibition costs, and artifact values.

Scalability: Designed to handle large datasets (like MoMA) without performance degradation.
