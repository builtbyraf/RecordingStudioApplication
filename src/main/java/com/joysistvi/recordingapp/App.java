package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.PlaylistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.cliview.UserView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.PlaylistRepositoryImpl;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.SongRepositoryImpl;
import com.joysistvi.recordingapp.repository.UserRepository;
import com.joysistvi.recordingapp.repository.UserRepositoryImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;
import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.PlaylistServiceImpl;
import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.SongServiceImpl;
import com.joysistvi.recordingapp.service.UserService;
import com.joysistvi.recordingapp.service.UserServiceImpl;

import java.util.Scanner;

public class App {
    private final Scanner scanner;
    private final UserView userView;
    private final ArtistView artistView;
    private final AlbumView albumView;
    private final SongView songView;
    private final PlaylistView playlistView;

    public App() {
        this.scanner = new Scanner(System.in);

        DbConnection dbConnection = new DbConnection();

        UserRepository userRepository = new UserRepositoryImpl(dbConnection);
        ArtistRepository artistRepository = new ArtistRepositoryImpl(dbConnection);
        AlbumRepository albumRepository = new AlbumRepositoryImpl(dbConnection);
        SongRepository songRepository = new SongRepositoryImpl(dbConnection);
        PlaylistRepository playlistRepository = new PlaylistRepositoryImpl(dbConnection);

        UserService userService = new UserServiceImpl(userRepository);
        ArtistService artistService = new ArtistServiceImpl(artistRepository);
        AlbumService albumService = new AlbumServiceImpl(albumRepository, artistRepository);
        SongService songService = new SongServiceImpl(songRepository, albumRepository);
        PlaylistService playlistService = new PlaylistServiceImpl(playlistRepository);

        this.userView = new UserView(userService, scanner);
        this.artistView = new ArtistView(artistService, scanner);
        this.albumView = new AlbumView(albumService, scanner);
        this.songView = new SongView(songService, scanner);
        this.playlistView = new PlaylistView(playlistService, songService, scanner);
    }

    public static void main(String[] args) {
        new App().run();
    }

    public void run() {
        while (true) {
            User currentUser = showAuthMenuAndAuthenticate();
            if (currentUser == null) {
                System.out.println("Goodbye!");
                break;
            }

            String role = currentUser.getRole() != null ? currentUser.getRole().trim().toUpperCase() : "USER";
            if ("ADMIN".equals(role)) {
                adminDashboard(currentUser);
            } else {
                userDashboard(currentUser);
            }
        }
        scanner.close();
    }

    private User showAuthMenuAndAuthenticate() {
        while (true) {
            clearScreen();
            System.out.println("\n==========================================");
            System.out.println("      RECORDING STUDIO MANAGEMENT APP");
            System.out.println("==========================================");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    User loggedIn = userView.promptLogin();
                    pressEnterToContinue();
                    if (loggedIn != null) {
                        return loggedIn;
                    }
                }
                case 2 -> {
                    clearScreen();
                    userView.promptCreateUser();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return null;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void adminDashboard(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("\n=== ADMIN DASHBOARD (" + currentUser.getUsername() + ") ===");
            System.out.println("1. Artists Management");
            System.out.println("2. Albums Management");
            System.out.println("3. Songs Management");
            System.out.println("4. Users Management");
            System.out.println("5. Playlists Management");
            System.out.println("0. Logout");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    artistView.handleMenu();
                }
                case 2 -> {
                    clearScreen();
                    albumView.handleMenu();
                }
                case 3 -> {
                    clearScreen();
                    songView.handleMenu();
                }
                case 4 -> {
                    clearScreen();
                    userView.handleMenu();
                }
                case 5 -> {
                    clearScreen();
                    playlistView.handleMenu();
                }
                case 0 -> {
                    System.out.println("Logging out...");
                    pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void userDashboard(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("\n=== USER DASHBOARD (" + currentUser.getUsername() + ") ===");
            System.out.println("1. Browse Catalog");
            System.out.println("2. Search Songs");
            System.out.println("3. Manage Playlist");
            System.out.println("4. Add / Remove Songs in Playlist");
            System.out.println("0. Logout");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> browseCatalog();
                case 2 -> {
                    clearScreen();
                    songView.promptSearchSongs();
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    playlistView.handleUserMenu(currentUser.getId());
                }
                case 4 -> {
                    clearScreen();
                    playlistView.handleManageSongsInPlaylist(currentUser.getId());
                }
                case 0 -> {
                    System.out.println("Logging out...");
                    pressEnterToContinue();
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
        while (true) {
            clearScreen();
            System.out.println("\n=== BROWSE CATALOG ===");
            System.out.println("1. View Artists");
            System.out.println("2. View Albums");
            System.out.println("3. View Songs");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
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