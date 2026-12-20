package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.PlaylistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.cliview.UserView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.*;
import com.joysistvi.recordingapp.service.*;

import java.util.Scanner;

// Starting point
public class App {

    private final Scanner scanner;
    private final UserView userView;
    private final ArtistView artistView;
    private final AlbumView albumView;
    private final SongView songView;
    private final PlaylistView playlistView;

    public App(Scanner scanner, UserView userView, ArtistView artistView, AlbumView albumView, SongView songView, PlaylistView playlistView) {
        this.scanner = scanner;
        this.userView = userView;
        this.artistView = artistView;
        this.albumView = albumView;
        this.songView = songView;
        this.playlistView = playlistView;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection db = new DbConnection();

        // 1. Wire Artist (Repository -> Service -> View)
        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
        ArtistService artistService = new ArtistServiceImpl(artistRepository);
        ArtistView artistView = new ArtistView(artistService, scanner);

        // 2. Wire Album (Repository -> Service -> View)
        AlbumRepository albumRepository = new AlbumRepositoryImpl(db);
        AlbumService albumService = new AlbumServiceImpl(albumRepository, artistRepository);
        AlbumView albumView = new AlbumView(albumService, scanner);

        // 3. Wire Song (Repository -> Service -> View)
        SongRepository songRepository = new SongRepositoryImpl(db);
        SongService songService = new SongServiceImpl(songRepository, albumRepository);
        SongView songView = new SongView(songService, scanner);

        // 4. Wire User (Repository -> Service -> View)
        UserRepository userRepository = new UserRepositoryImpl(db);
        UserService userService = new UserServiceImpl(userRepository);
        UserView userView = new UserView(userService, scanner);

        PlaylistRepository playlistRepository = new PlaylistRepositoryImpl(db);
        PlaylistService playlistService = new PlaylistServiceImpl(playlistRepository);
        PlaylistView playlistView = new PlaylistView(playlistService, scanner);

        App app = new App(scanner, userView, artistView, albumView, songView, playlistView);
        app.run();

        scanner.close();
    }

    public void run() {

        while (true) {
            User currentUser = showAuthMenuAndAuthenticate();
            if (currentUser == null) {
                clearScreen();
                System.out.println("\nExiting Recording Studio App. Goodbye!");
                break;
            }

            clearScreen();
            // Any logged-in user enter the album menu
            System.out.println("\nWelcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ")!");
            pressEnterToContinue();

            if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                adminDashboard();
            } else {
                userDashboard(currentUser);
            }

            System.out.println("\nLogged out " + currentUser.getUsername() + ".");
            pressEnterToContinue();
        }
    }

    private void userDashboard(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("\n=== USER DASHBOARD ===");
            System.out.println("1. Browse Artists, Albums, Songs");
            System.out.println("2. Search Songs");
            System.out.println("3. Manage Playlist");
            System.out.println("4. Add / Remove Songs in Playlist");
            System.out.println("0. Logout");

            int choice = promptForInt("Choice: ");

            switch (choice) {
                case 1 -> browseCatalog();
                case 2 -> {
                    clearScreen();
                    songView.promptSearchSongs();
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    //playlistView.handleMenu(currentUser.getId());
                }
                case 4 -> {
                    clearScreen();
                    //playlistView.handleManageSongsInPlaylist(currentUser.getId());
                }
                case 0 -> {
                    clearScreen();
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void adminDashboard() {
        while (true) {
            clearScreen();

            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("1. Song Management");
            System.out.println("2. Artist Management");
            System.out.println("3. Album Management");
            System.out.println("4. Playlist Management");
            System.out.println("5. Users Management");
            System.out.println("0. Back");

            int choice = promptForInt("Choice: ");

            switch (choice) {
                case 1 -> {
                    clearScreen();
                    songView.handleMenu();
                }
                case 2 -> {
                    clearScreen();
                    artistView.handleMenu();
                }
                case 3 -> {
                    clearScreen();
                    albumView.handleMenu();
                }
                case 4 -> {
                    clearScreen();
                    playlistView.handleMenu();
                }
                case 5 -> {
                    clearScreen();
                    userView.handleMenu();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }



    private void browseCatalog() {
        clearScreen();
        System.out.println("\n=== BROWSE CATALOG ===");
        System.out.println("1. View Artists");
        System.out.println("2. View Albums");
        System.out.println("3. View Songs");
        System.out.println("0. Back");

        int choice = promptForInt("Choice: ");

        switch (choice) {
            case 1 -> {
                clearScreen();
                artistView.displayAllArtists();
                pressEnterToContinue();
            }
            case 2 -> {
                clearScreen();
                albumView.displayAllAlbums();
                pressEnterToContinue();
            }
            case 3 -> {
                clearScreen();
                songView.displayAllSongs();
                pressEnterToContinue();
            }
            case 0 -> { return; }
            default -> {
                System.out.println("Invalid Choice: Please try again.");
                pressEnterToContinue();
            }
        }
    }

    private User showAuthMenuAndAuthenticate() {
        clearScreen();
        while (true) {
            System.out.println("\n=== RECORDING STUDIO APP ===");
            System.out.println("1. Login");
            System.out.println("2. Register Account");
            System.out.println("3. Exit");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1:
                    User loggedInUser = userView.promptLogin();

                    if (loggedInUser != null) {
                        return loggedInUser;
                    }
                    pressEnterToContinue();
                    break;
                case 2:
                    userView.promptCreateUser();
                    pressEnterToContinue();
                    break;
                case 0:
                    return null;
                default:
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
            }

        }
    }



    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }


    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}


/*
===============================================================================
                             Build &  Wiring Order (Bottom-Up)
===============================================================================

    Model
    │
    ▼
    Repository
     │
     ▼
    Service
     │
     ▼
    View
     │
     ▼
    Main Application (App)


===============================================================================
                    DATA FLOW (Top-Down)
===============================================================================

REQUEST FLOW (DML: Save / Insert / Update / Delete)

User/App
  ↓
View
  ↓
Service
  ↓
Repository (DAO)
  ↓
Database


RESPONSE FLOW (Retrieve / Search)

Database
  ↓
Repository (DAO)
  ↓
Service
  ↓
View
  ↓
User


 */