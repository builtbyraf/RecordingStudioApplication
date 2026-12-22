package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.service.AlbumService;

import java.util.List;
import java.util.Scanner;

public class AlbumView {
    private final AlbumService albumService;
    private final Scanner scanner;

    public AlbumView(AlbumService albumService, Scanner scanner) {
        this.albumService = albumService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n=== ALBUM MANAGEMENT ===");
            System.out.println("1. View All Active Albums");
            System.out.println("2. Create Album");
            System.out.println("3. Update Album");
            System.out.println("4. Search Albums");
            System.out.println("5. Archive Album");
            System.out.println("6. Restore Album");
            System.out.println("7. Delete Album");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    displayAllAlbums();
                    pressEnterToContinue();
                }
                case 2 -> {
                    clearScreen();
                    promptCreateAlbum();
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    promptUpdateAlbum();
                    pressEnterToContinue();
                }
                case 4 -> {
                    clearScreen();
                    promptSearchAlbums();
                    pressEnterToContinue();
                }
                case 5 -> {
                    clearScreen();
                    promptArchiveAlbum();
                    pressEnterToContinue();
                }
                case 6 -> {
                    clearScreen();
                    promptRestoreAlbum();
                    pressEnterToContinue();
                }
                case 7 -> {
                    clearScreen();
                    promptDeleteAlbum();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void displayAllAlbums() {
        printAlbumTable("----- Active Albums -----", albumService.getAllActiveAlbums(),
                "No active albums found.");
    }

    public void displayArchivedAlbums() {
        printAlbumTable("----- Archived Albums -----", albumService.getAllArchivedAlbums(),
                "No archived albums found.");
    }

    public void promptCreateAlbum() {
        System.out.println("\n=== CREATE Album ===");
        System.out.print("Enter album name: ");
        String name = scanner.nextLine();
        int year = promptForInt("Enter release year: ");
        int artistId = promptForInt("Enter artist ID: ");

        if (albumService.createAlbum(name, year, artistId)) {
            System.out.println("Album '" + name.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create album.");
        }
    }

    public void promptUpdateAlbum() {
        System.out.println("\n=== UPDATE Album ===");
        List<Album> active = albumService.getAllActiveAlbums();
        printAlbumTable("----- Active Albums -----", active, "No active albums found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter album ID to update: ");
        Album current = albumService.getAlbumById(id);
        if (current == null) {
            System.out.println("Album not found or invalid ID.");
            return;
        }

        System.out.print("Enter new album name (press Enter to keep current [" + current.getName() + "]): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = current.getName();
        }

        int year = promptForOptionalInt("Enter new year (press Enter to keep current [" + current.getYear() + "]): ",
                current.getYear());
        int artistId = promptForOptionalInt("Enter new artist ID (press Enter to keep current ["
                + current.getArtistId() + "]): ", current.getArtistId());

        if (albumService.updateAlbum(id, name, year, artistId)) {
            System.out.println("Album updated successfully!");
            displayAllAlbums();
        } else {
            System.out.println("No album updated (check ID or input).");
        }
    }

    public void promptDeleteAlbum() {
        System.out.println("\n=== DELETE Album ===");
        List<Album> active = albumService.getAllActiveAlbums();
        printAlbumTable("----- Active Albums -----", active, "No active albums found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter album ID to delete: ");
        if (albumService.deleteAlbum(id)) {
            System.out.println("Album ID " + id + " deleted successfully!");
        } else {
            System.out.println("No album deleted (check ID or linked songs).");
        }
    }

    public void promptArchiveAlbum() {
        System.out.println("\n=== ARCHIVE Album ===");
        List<Album> active = albumService.getAllActiveAlbums();
        printAlbumTable("----- Active Albums -----", active, "No active albums found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter album ID to archive: ");
        if (albumService.archiveAlbum(id)) {
            System.out.println("Album ID " + id + " archived successfully!");
        } else {
            System.out.println("No album archived (check ID or input).");
        }
    }

    public void promptRestoreAlbum() {
        System.out.println("\n=== RESTORE Album ===");
        List<Album> archived = albumService.getAllArchivedAlbums();
        if (archived == null || archived.isEmpty()) {
            System.out.println("There are no archived albums to restore.");
            return;
        }
        printAlbumTable("----- Archived Albums -----", archived, "No archived albums found.");

        int id = promptForInt("Enter album ID to restore: ");
        if (albumService.restoreAlbum(id)) {
            System.out.println("Album ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived album restored (check ID or input).");
        }
    }

    public void promptSearchAlbums() {
        System.out.println("\n=== SEARCH Albums ===");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<Album> matches = albumService.searchAlbums(keyword);
        printAlbumTable("----- Search Results (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active albums found.");
    }

    private void printAlbumTable(String header, List<Album> albums, String emptyMessage) {
        String border = "+------+---------------------------+------+---------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-4s | %-25s |%n", "ID", "Album Name", "Year", "Artist");
        System.out.println(border);

        if (albums == null || albums.isEmpty()) {
            System.out.printf("| %-67s |%n", truncate(emptyMessage, 67));
            System.out.println(border);
            return;
        }

        for (Album album : albums) {
            System.out.printf("| %-4d | %-25s | %-4d | %-25s |%n",
                    album.getId(),
                    truncate(album.getName(), 25),
                    album.getYear(),
                    truncate(album.getArtistName(), 25));
        }
        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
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

    private int promptForOptionalInt(String promptMessage, int currentValue) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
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