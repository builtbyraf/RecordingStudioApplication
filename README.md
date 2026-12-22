# 🎵 RecordingStudioApplication

A Java console application for managing a recording studio's catalog of **artists, albums, songs, users, and playlists**. Built with **JDBC and MySQL/MariaDB** using a clean **3-tier architecture**, with BCrypt login, role-based dashboards, and soft delete (archive / restore) across every entity.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Use Cases](#use-cases)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Sample Usage](#sample-usage)
- [Design Decisions](#design-decisions)
- [Learning Path (3-Day Plan)](#learning-path-3-day-plan)
- [Troubleshooting](#troubleshooting)
- [Author](#author)

---

## Features

- **Full CRUD** for Artists, Albums, Songs, Users, and Playlists
- **Soft delete (archive / restore)** for every entity, so data is never lost by accident, plus **permanent delete** when it is really needed
- **Search** by keyword for Artists, Albums, Songs, Users, and Playlists
- **Login and registration** with BCrypt password hashing
- **Role-based access control**:
  - `USER`: browse the catalog, search songs, and manage their own playlists
  - `ADMIN`: manage Artists, Albums, Songs, Users, and Playlists
- **Many-to-many playlists**: add and remove songs in a playlist (`playlist_songs`)
- **Multiple playlists per user**: users can keep separate playlists and pick one when managing songs
- **Input validation in the service layer**: blank values, non-positive IDs, year range (1900-2100), song length format (`M:SS`), email format, minimum password length (6), and valid roles
- **Stable console UX**:
  - Numeric prompts re-ask on letters, symbols, or blank input instead of crashing
  - Friendly messages for duplicate entries and for records that are still linked to other records
  - Press **Enter to keep the current value** when updating
  - Aligned `printf` tables with `...` truncation, and a message row when a list is empty
  - `clearScreen()` between major menus
  - Logout returns to the Login / Register / Exit menu; the app only closes when you choose **Exit**
- **SQL injection safe**: every query uses `PreparedStatement`

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Database | MySQL 8.x / MariaDB 10.4+ (XAMPP works) |
| Data access | JDBC (`PreparedStatement`, try-with-resources) |
| Build tool | Maven |
| Database driver | MySQL Connector/J (`com.mysql:mysql-connector-j`) |
| Password hashing | jBCrypt (`org.mindrot:jbcrypt`) |
| IDE (recommended) | IntelliJ IDEA |

---

## Architecture

The app follows a **3-tier architecture** with a strict one-way flow:

```
┌──────────────────────┐
│  Presentation Tier   │   cliview: Scanner input, System.out output
└──────────┬───────────┘
           │ calls
┌──────────▼───────────┐
│     Service Tier     │   Business logic and validation
└──────────┬───────────┘
           │ calls
┌──────────▼───────────┐
│  Data Access Tier    │   Repositories: JDBC and SQL only
└──────────┬───────────┘
           │
        ┌──▼──┐
        │MySQL│
        └─────┘
```

| Tier | Package | Responsibility | Must **not** |
|---|---|---|---|
| **Presentation** | `cliview` | Show menus, read input, display tables and messages | Contain SQL or business rules |
| **Service** | `service` | Validate data, enforce rules, hash passwords, coordinate repositories | Read keyboard input |
| **Repository** | `repository` | Run SQL through JDBC, map rows to objects | Validate business rules |

The **model** package (plain Java objects) and **config** package (database connection) are shared by all tiers.

**Wiring order (bottom-up):** `DbConnection -> Repository -> Service -> View -> App`

**Request flow (top-down):** `App -> View -> Service -> Repository -> Database`

**Key principles applied:** Separation of Concerns, DRY, composition over inheritance (constructor injection), and programming to interfaces.

---

## Project Structure

```
RecordingStudioApplication
├── pom.xml
├── README.md
├── studio_db.sql                     # Database schema and sample data
└── src/main/java/com/joysistvi/recordingapp
    ├── App.java                      # Entry point: wires the tiers, auth loop, dashboards
    ├── config
    │   └── DbConnection.java         # Database connection settings
    ├── model
    │   ├── Artist.java
    │   ├── Album.java
    │   ├── Song.java
    │   ├── Playlist.java
    │   └── User.java
    ├── cliview                       # Tier 1: presentation
    │   ├── ArtistView.java
    │   ├── AlbumView.java
    │   ├── SongView.java
    │   ├── PlaylistView.java
    │   └── UserView.java
    ├── service                       # Tier 2: business logic
    │   ├── ArtistService.java        (interface)
    │   ├── ArtistServiceImpl.java
    │   └── ...                       (same pattern for Album, Song, Playlist, User)
    └── repository                    # Tier 3: data access
        ├── ArtistRepository.java     (interface)
        ├── ArtistRepositoryImpl.java
        └── ...                       (same pattern for Album, Song, Playlist, User)
```

---

## Database Design

**Database name:** `studio_db`

**SQL file location:** [`studio_db.sql`](studio_db.sql) in the repository root. It creates all tables, keys, and constraints, and inserts sample data.

### Entity relationships

- An **Artist** creates many **Albums**
- An **Album** contains many **Songs**
- A **User** owns many **Playlists**
- A **Playlist** contains many **Songs** (many-to-many through `playlist_songs`)

```mermaid
erDiagram
    ARTISTS ||--o{ ALBUMS : creates
    ALBUMS ||--o{ SONGS : contains
    USERS ||--o{ PLAYLISTS : owns
    PLAYLISTS ||--o{ PLAYLIST_SONGS : contains
    SONGS ||--o{ PLAYLIST_SONGS : "appears in"

    ARTISTS {
        int id PK
        varchar name
        boolean is_archived
    }
    ALBUMS {
        int id PK
        varchar name
        int year
        int artist_id FK
        boolean is_archived
    }
    SONGS {
        int id PK
        varchar title
        varchar genre
        varchar length
        int album_id FK
        boolean is_archived
    }
    USERS {
        int id PK
        varchar username
        varchar password
        varchar email
        varchar role
        timestamp created_at
        boolean is_archived
    }
    PLAYLISTS {
        int id PK
        varchar name
        timestamp date_created
        int user_id FK
        boolean is_archived
    }
    PLAYLIST_SONGS {
        int id PK
        int playlist_id FK
        int song_id FK
    }
```

### Tables

| Table | Columns |
|---|---|
| `artists` | `id`, `name`, `is_archived` (default `0`) |
| `albums` | `id`, `name`, `year`, `artist_id` (FK), `is_archived` (default `0`) |
| `songs` | `id`, `title`, `genre`, `length` (text, e.g. `3:45`), `album_id` (FK), `is_archived` (default `0`) |
| `users` | `id`, `username` (unique), `password` (BCrypt hash), `email` (unique), `role` (`USER` or `ADMIN`, default `USER`), `created_at`, `is_archived` (default `0`) |
| `playlists` | `id`, `name`, `date_created`, `user_id` (FK, not unique, so a user can have several playlists), `is_archived` (default `0`) |
| `playlist_songs` | `id`, `playlist_id` (FK), `song_id` (FK), unique pair (`playlist_id`, `song_id`) so a song is added only once per playlist |

> Foreign keys use `ON UPDATE CASCADE` and do **not** cascade deletes. A record that is still linked to others cannot be permanently deleted. The app shows a friendly message and you can archive it instead.

---

## Use Cases

**Both actors:** Login

**User:**
- Register Account
- Browse Artists, Albums, and Songs
- Search Songs
- Manage Own Playlists (view, create, rename, delete)
- Add / Remove Songs in a Playlist

**Admin:**
- Manage Artists (including archive and restore)
- Manage Albums (including archive and restore)
- Manage Songs (including archive and restore)
- Manage Users (including role changes, archive and restore)
- Manage Playlists (including archive and restore)

> Self-registration always creates an account with role `USER`. Admin accounts are created by promoting a registered account in the database (see below).

---

## Getting Started

### Prerequisites

- **JDK 17** or newer
- **MySQL 8.x** or **MariaDB** running locally (for example, through XAMPP)
- **Maven 3.8+** (or use the one bundled with IntelliJ IDEA)
- Git

### 1. Clone the repository

```bash
git clone https://github.com/builtbyraf/RecordingStudioApplication.git
cd RecordingStudioApplication
```

### 2. Create the database

**Option 1: phpMyAdmin**

1. Click **New** and create a database named `studio_db` (collation `utf8mb4_general_ci`).
2. Select `studio_db`, open the **Import** tab, choose `studio_db.sql` from the project root, and click **Import**.

**Option 2: MySQL command line**

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS studio_db"
mysql -u root -p studio_db < studio_db.sql
```

This creates all tables and inserts sample artists, albums, songs, users, and playlists.

### 3. Configure the connection

Open `src/main/java/com/joysistvi/recordingapp/config/DbConnection.java` and update the credentials if yours are different:

```java
private final static String URL = "jdbc:mysql://localhost:3306/studio_db";
private final static String USERNAME = "root";
private final static String PASSWORD = "";
```

> ⚠️ Never commit real passwords to GitHub. The defaults above are the local XAMPP defaults.

### 4. Create an admin account

The sample data includes an `admin` account, but its password is not published. To get an admin you can log in with:

1. Run the app and choose **2. Register** to create a normal account.
2. Promote it in phpMyAdmin or the MySQL CLI (with `studio_db` selected):

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

3. Log out and log in again. The role is read at login.

> Sample users in the SQL file store BCrypt hashes, not plain text. Register your own account instead of trying to guess theirs.

---

## Running the App

### Option A: From IntelliJ IDEA

1. Open the project and let Maven import the dependencies.
2. Make sure MySQL/MariaDB is running and `studio_db` is imported.
3. Run `App.java`.
4. (Optional) To make screen clearing work, turn on **Run Configuration → Modify options → Emulate terminal in output console**.

### Option B: From the terminal

`mvn package` alone does not bundle the dependencies into one jar, so run the compiled classes with the dependency jars on the classpath:

```bash
mvn clean compile dependency:copy-dependencies
```

Then run it:

```powershell
# Windows
java -cp "target/classes;target/dependency/*" com.joysistvi.recordingapp.App
```

```bash
# macOS / Linux
java -cp "target/classes:target/dependency/*" com.joysistvi.recordingapp.App
```

### Option C: Build the jar with IntelliJ Artifacts

This method builds a runnable `.jar` directly from IntelliJ, without Maven.

#### Step 1: Create the artifact

1. Go to **File → Project Structure → Artifacts**.
2. Click **+ (Add) → JAR → From modules with dependencies**.
3. Under **Main Class**, select `App` (the class that contains the `main()` method).
4. Leave the other settings as default, then click **OK**.
5. Click **Apply**, then **OK**.

#### Step 2: Build the artifact

1. Go to **Build → Build Artifacts**.
2. Select your artifact (for example, `RecordingStudioApplication:jar`) and click **Build**.
3. Wait for the progress bar at the bottom right of IntelliJ to finish.

#### Step 3: Find the artifact folder name

Open a terminal in your project's root folder, then list the contents of `out\artifacts`:

```powershell
dir out\artifacts
```

The folder name shown is your artifact folder (for example, `RecordingStudioApplication_jar`).

#### Step 4: Go into the artifact folder

Use a **relative path** (do not start with `\`):

```powershell
cd out\artifacts\RecordingStudioApplication_jar
dir
```

#### Step 5: Run the jar

```powershell
java -jar RecordingStudioApplication.jar
```

Use the exact `.jar` filename shown by `dir`.

#### Notes

- Run these commands from your project root so the relative paths work.
- Rebuild the artifact (**Build → Build Artifacts → Rebuild**) every time you change the code, otherwise the jar will run the old version.
- Make sure MySQL is running and the credentials in `DbConnection.java` are correct before running.

---

## Sample Usage

**Authentication menu**

```
==========================================
      RECORDING STUDIO MANAGEMENT APP
==========================================
1. Login
2. Register
0. Exit
Choose an option: 1
Enter username: admin
Enter password: your_password
```

> The console does not hide the password while you type, so be careful when others can see your screen.

**Admin dashboard**

```
=== ADMIN DASHBOARD (admin) ===
1. Artists Management
2. Albums Management
3. Songs Management
4. Users Management
5. Playlists Management
0. Logout
Choose an option: 3
```

**Songs management**

```
1. View All Active Songs
2. Create Song
3. Update Song
4. Search Songs
5. Archive Song
6. Restore Song
7. Delete Song
0. Back
```

**Song table** (long values are truncated with `...` so the columns stay aligned)

```
+------+---------------------------+--------------+--------+----------------------+
| ID   | Title                     | Genre        | Length | Album                |
+------+---------------------------+--------------+--------+----------------------+
| 1    | Fall                      | Indie Folk   | 4:01   | Limasawa Street      |
| 2    | Ang Huling El Bimbo       | Alternati... | 7:27   | Cutterpillow         |
| 3    | Bawat Piyesa              | Indie Folk   | 6:26   | Kulayan Natin        |
+------+---------------------------+--------------+--------+----------------------+
```

**User dashboard**

```
=== USER DASHBOARD (your_username) ===
1. Browse Catalog
2. Search Songs
3. Manage Playlist
4. Add / Remove Songs in Playlist
0. Logout
```

**Archive and restore:** choosing **5. Archive Song** removes a song from the active list and moves it to the archived list. **6. Restore Song** lists the archived songs first and brings the one you pick back. If nothing is archived, the app says so and does not ask for an ID.

---

## Design Decisions

- **Role stored as `VARCHAR`** (`USER` or `ADMIN`) instead of a boolean or enum to keep the code simple and beginner-friendly.
- **Soft delete for every entity** (`is_archived`), so records can be restored and history is not broken by a delete.
- **BCrypt for passwords**: plain-text passwords are never stored. Login catches a malformed or non-BCrypt hash and shows a message instead of crashing.
- **Service owns validation**: blank values, bad IDs, year range, song length format, email format, role, and password length are checked before the repository is called, so invalid input never reaches the database.
- **Repositories translate known database errors** (duplicate entries and still-linked records) into friendly messages instead of stack traces.
- **Multiple playlists per user** (`playlists.user_id` is not unique), with a playlist selection prompt when managing songs.
- **No delete cascade**: linked records block a permanent delete, which protects data. Archive is the safe alternative.
- **Interfaces for services and repositories** so implementations can be swapped (for example, for testing).
- **Song `length` stored as text** (for example, `3:45`) and validated against the `M:SS` format.

---

## Learning Path (3-Day Plan)

The project is built progressively in a 3-day class (3 hours per day: about 1 hour of discussion and demo, then 2 hours of hands-on activity).

| Day | Topic | Student Activity |
|---|---|---|
| **1** | JDBC fundamentals: everything inside `Main` (connect, list, create) | Finish CRUD in `Main`: update, archive, restore, search, view archived |
| **2** | 3-tier architecture: refactor `Main` into Presentation, Service, and Repository tiers | Build Artist, Album, and Song features using the same structure |
| **3** | Complete the application: Users, Playlists, login, role-based dashboards | Integrate all modules, apply search and archive consistently, final testing |

**Goal:** by the end, students understand JDBC and SQL first, then see why architecture matters, then scale it into a complete application.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `Unknown database 'studio_db'` | Create the `studio_db` database, then import `studio_db.sql` |
| `Unknown column 'is_archived'` | Your tables are from an older script. Re-import `studio_db.sql` |
| `Access denied for user 'root'` | Check the `USERNAME` and `PASSWORD` values in `DbConnection.java` |
| `Communications link failure` | Make sure MySQL/MariaDB is running on port 3306 |
| `No suitable driver found for jdbc:mysql://...` | Run from IntelliJ, or use the classpath command in Option B, so the driver jar is included |
| `Login Error: Account password hash is invalid` | That user's password is not a BCrypt hash. Register a new account, or reset the password in **Users Management** |
| Cannot log in as `admin` | Register your own account and promote it (see **Create an admin account**) |
| "Cannot delete ... linked records" message | The record is still used by other records. Remove the linked records first, or archive it instead |
| Screen does not clear in IntelliJ | Enable **Emulate terminal in output console** in the Run Configuration |
| `mvn` is not recognized (Windows) | Add Maven's `bin` folder to the `PATH` environment variable and reopen the terminal |

---

## Author

**John Rafael M. Lirio**

Built as a class project for the Programming (Java) NC III track.
