# Recording Studio Console Application

A layered Java 17 console CRUD application for managing recording studio catalogs (`artists`, `albums`, `songs`), user accounts (`users`), and user playlists (`playlists`, `playlist_songs`) backed by MySQL/MariaDB (`studio_db`). Built to demonstrate clean separation of concerns across repository, service, and CLI view layers, role-based access control, BCrypt authentication, soft-delete archiving, and defensive input validation.

---

## Overview & Features

* **Authentication & RBAC**
  * User registration and login backed by `org.mindrot.jbcrypt.BCrypt` password hashing.
  * Graceful invalid-hash handling in `UserServiceImpl.loginUser()` so legacy unhashed rows do not crash authentication.
  * Role-based dashboards separating `ADMIN` management workflows from `USER` browsing and playlist workflows.
* **Catalog & Account CRUD**
  * Full create, read, update, search, archive (soft delete), restore, and permanent delete operations for `artists`, `albums`, `songs`, `users`, and `playlists`.
  * Foreign-key conflict checks (`1062` duplicate entry, `1451` restrict/linked records) and parent-archive filtering so archived artists or albums do not leak into active catalog views.
* **User Playlist Management**
  * Supports multiple playlists per user (`playlists.user_id` non-unique) with playlist selection prompts.
  * Add and remove active songs inside a selected playlist through the `playlist_songs` join table, guarded by `uq_playlist_song`.
* **Console UI/UX Polish**
  * Fixed-width `printf` ASCII tables with truncation (`...`) and empty-state border alignment.
  * Numeric and blank-input validation loops (`NumberFormatException` safe) and ANSI `clearScreen()` transitions across menus.

---

## Use Cases & Sample Usage

### Admin Workflows
1. Authenticate with an `ADMIN` account (e.g., `admin`) to enter the **Admin Dashboard**.
2. Open **Artists / Albums / Songs / Playlists Management** to create, edit, search, archive, restore, or delete records.
3. Open **Users Management** to register accounts, update profile fields/roles/passwords, archive/restore users, or inspect linked-playlist delete restrictions.
4. Choose `0. Logout` to return to the authentication menu without terminating the JVM.

### User Workflows
1. Register a new account or log in with a `USER` account to enter the **User Dashboard**.
2. Select **Browse Catalog** to inspect active artists, albums, and songs, or **Search Songs** by keyword.
3. Select **Manage Playlist** to view, create, rename, or delete personal playlists.
4. Select **Add / Remove Songs in Playlist** to pick a playlist and manage its tracks.
5. Choose `0. Logout` to return to the auth menu, or `0. Exit` from the auth menu to quit cleanly.

---

## Tech Stack

* **Language:** Java 17
* **Build Tool:** Maven (`pom.xml`)
* **Database Connectivity:** JDBC with MySQL Connector/J
* **Security:** jBCrypt (`org.mindrot:jbcrypt`)
* **Database:** MySQL / MariaDB (`studio_db`)

---

## Architecture & Layer Wiring

The application follows a layered console architecture under `com.joysistvi.recordingapp`:

* **`config` (`DbConnection.java`):** Creates JDBC connections to `studio_db`.
* **`model` (`Artist`, `Album`, `Song`, `User`, `Playlist`):** Domain entities and constructors used across layers.
* **`repository` (`*Repository`, `*RepositoryImpl`):** Parameterized `PreparedStatement` queries, `JOIN` projections, archive state guards, and SQL error mapping.
* **`service` (`*Service`, `*ServiceImpl`):** Field-length and format checks (such as `M:SS` song lengths and `ADMIN`/`USER` roles), BCrypt hashing/verification, and parent-entity existence checks.
* **`cliview` (`ArtistView`, `AlbumView`, `SongView`, `UserView`, `PlaylistView`):** Menu loops, `Scanner` prompts, table rendering, and screen clearing.
* **`App.java`:** Wires repositories, services, and views, manages the auth loop, and routes `ADMIN` and `USER` dashboards.

### Data Flow
`App` / `cliview` -> `service` (validation & BCrypt) -> `repository` (JDBC SQL) -> MySQL/MariaDB (`studio_db`) -> mapped model lists back to `cliview`.

---

## Project Structure

```text
.
├── pom.xml
├── README.md
├── database/
│   └── studio_db.sql
└── src/
    └── main/
        └── java/
            └── com/
                └── joysistvi/
                    └── recordingapp/
                        ├── App.java
                        ├── cliview/
                        │   ├── AlbumView.java
                        │   ├── ArtistView.java
                        │   ├── PlaylistView.java
                        │   ├── SongView.java
                        │   └── UserView.java
                        ├── config/
                        │   └── DbConnection.java
                        ├── model/
                        │   ├── Album.java
                        │   ├── Artist.java
                        │   ├── Playlist.java
                        │   ├── Song.java
                        │   └── User.java
                        ├── repository/
                        │   ├── AlbumRepository.java
                        │   ├── AlbumRepositoryImpl.java
                        │   ├── ArtistRepository.java
                        │   ├── ArtistRepositoryImpl.java
                        │   ├── PlaylistRepository.java
                        │   ├── PlaylistRepositoryImpl.java
                        │   ├── SongRepository.java
                        │   ├── SongRepositoryImpl.java
                        │   ├── UserRepository.java
                        │   └── UserRepositoryImpl.java
                        └── service/
                            ├── AlbumService.java
                            ├── AlbumServiceImpl.java
                            ├── ArtistService.java
                            ├── ArtistServiceImpl.java
                            ├── PlaylistService.java
                            ├── PlaylistServiceImpl.java
                            ├── SongService.java
                            ├── SongServiceImpl.java
                            ├── UserService.java
                            └── UserServiceImpl.java
```

---

## Database Design

The schema and seed script live at **`database/studio_db.sql`** and target **`studio_db`**:

* **`artists`:** `id`, `name` (`VARCHAR(50)`), `is_archived`.
* **`albums`:** `id`, `name` (`VARCHAR(100)`), `year`, `artist_id` (FK -> `artists.id`, `ON UPDATE CASCADE`), `is_archived`.
* **`songs`:** `id`, `title` (`VARCHAR(150)`), `genre` (`VARCHAR(50)`), `length` (`VARCHAR(10)`), `album_id` (FK -> `albums.id`, `ON UPDATE CASCADE`), `is_archived`.
* **`users`:** `id`, `username` (`VARCHAR(50)`, `uq_username`), `password` (`VARCHAR(255)`), `email` (`VARCHAR(100)`, `uq_email`), `role`, `created_at`, `is_archived`.
* **`playlists`:** `id`, `name` (`VARCHAR(100)`), `date_created`, `user_id` (FK -> `users.id`, `ON UPDATE CASCADE`), `is_archived`.
* **`playlist_songs`:** `id`, `playlist_id` (FK -> `playlists.id`, `ON DELETE CASCADE ON UPDATE CASCADE`), `song_id` (FK -> `songs.id`, `ON DELETE CASCADE ON UPDATE CASCADE`), `uq_playlist_song (playlist_id, song_id)`.

---

## Getting Started & Running the App

1. **Install prerequisites:** JDK 17+, Maven 3.8+, and MySQL or MariaDB (e.g., via XAMPP).
2. **Import the database:** Run `database/studio_db.sql` in phpMyAdmin or the MySQL CLI to create `studio_db`, its constraints, and its sanitized seed records.
3. **Configure JDBC:** Verify host, port, database name (`studio_db`), username, and password in `DbConnection.java`.
4. **Compile and run:**
   ```bash
   mvn clean compile exec:java -Dexec.mainClass=com.joysistvi.recordingapp.App
   ```
   *(Note: `mvn package` produces a standard Maven artifact unless a shade/assembly plugin is configured in `pom.xml`.)*

---

## Design Decisions & Troubleshooting

* **Multiple playlists per user:** Kept `playlists.user_id` non-unique so users can maintain separate playlists and choose one interactively instead of being locked to a single record.
* **Soft-delete + cascade behavior:** Archiving hides records via `is_archived = 1`; `playlist_songs` cascades deletes when a playlist or song is removed, while parent entities (`artists`, `albums`, `users`) surface friendly messages on `1451` restrict errors.
* **Invalid password hash on login:** If an account has an unhashed or malformed password string, `loginUser()` catches `IllegalArgumentException` and advises updating it in **Users Management**.
* **Duplicate username/email or song errors:** Handled cleanly via pre-checks and MySQL `1062` messages rather than stack traces.
* **ANSI screen clearing:** `\033[H\033[2J` renders cleanly in Windows Terminal, PowerShell, CMD, and Unix terminals; embedded IDE consoles may display control characters or keep scrollback.

---

## Learning Path (3-Day Plan)

* **Day 1 - Data Layer:** Design `studio_db`, configure `DbConnection`, implement models, and write JDBC repositories with `PreparedStatement` and archive filters.
* **Day 2 - Domain & CLI Layer:** Add service validation rules, BCrypt authentication, error handling, and aligned `cliview` CRUD menus.
* **Day 3 - Integration & Release:** Wire `App.java` RBAC dashboards and user playlist song management, test edge cases (blank/non-numeric inputs, logout/exit, archive/restore), and finalize `database/studio_db.sql` and `README.md`.

---

## Author

John Rafael M. Lirio