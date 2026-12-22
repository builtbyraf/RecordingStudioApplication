package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class SongView {
    private final SongService songService;
    private final Scanner scanner;

    public SongView(SongService songService, Scanner scanner) {
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n=== SONG MANAGEMENT ===");
            System.out.println("1. View All Active Songs");
            System.out.println("2. Create Song");
            System.out.println("3. Update Song");
            System.out.println("4. Search Songs");
            System.out.println("5. Archive Song");
            System.out.println("6. Restore Song");
            System.out.println("7. Delete Song");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    displayAllSongs();
                    pressEnterToContinue();
                }
                case 2 -> {
                    clearScreen();
                    promptCreateSong();
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    promptUpdateSong();
                    pressEnterToContinue();
                }
                case 4 -> {
                    clearScreen();
                    promptSearchSongs();
                    pressEnterToContinue();
                }
                case 5 -> {
                    clearScreen();
                    promptArchiveSong();
                    pressEnterToContinue();
                }
                case 6 -> {
                    clearScreen();
                    promptRestoreSong();
                    pressEnterToContinue();
                }
                case 7 -> {
                    clearScreen();
                    promptDeleteSong();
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

    public void displayAllSongs() {
        printSongTable("----- Active Songs -----", songService.getAllActiveSongs(),
                "No active songs found.");
    }

    public void displayArchivedSongs() {
        printSongTable("----- Archived Songs -----", songService.getAllArchivedSongs(),
                "No archived songs found.");
    }

    public void promptCreateSong() {
        System.out.println("\n=== CREATE Song ===");
        System.out.print("Enter song title: ");
        String title = scanner.nextLine();
        System.out.print("Enter genre: ");
        String genre = scanner.nextLine();
        System.out.print("Enter length (e.g., 3:45): ");
        String length = scanner.nextLine();
        int albumId = promptForInt("Enter album ID: ");

        if (songService.createSong(title, genre, length, albumId)) {
            System.out.println("Song '" + title.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create song.");
        }
    }

    public void promptUpdateSong() {
        System.out.println("\n=== UPDATE Song ===");
        List<Song> active = songService.getAllActiveSongs();
        printSongTable("----- Active Songs -----", active, "No active songs found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter song ID to update: ");
        Song current = songService.getSongById(id);
        if (current == null) {
            System.out.println("Song not found or invalid ID.");
            return;
        }

        System.out.print("Enter new title (press Enter to keep current [" + current.getTitle() + "]): ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            title = current.getTitle();
        }

        System.out.print("Enter new genre (press Enter to keep current [" + current.getGenre() + "]): ");
        String genre = scanner.nextLine().trim();
        if (genre.isEmpty()) {
            genre = current.getGenre();
        }

        System.out.print("Enter new length (press Enter to keep current [" + current.getLength() + "]): ");
        String length = scanner.nextLine().trim();
        if (length.isEmpty()) {
            length = current.getLength();
        }

        int albumId = promptForOptionalInt("Enter new album ID (press Enter to keep current ["
                + current.getAlbumId() + "]): ", current.getAlbumId());

        if (songService.updateSong(id, title, genre, length, albumId)) {
            System.out.println("Song updated successfully!");
            displayAllSongs();
        } else {
            System.out.println("No song updated (check ID or input).");
        }
    }

    public void promptDeleteSong() {
        System.out.println("\n=== DELETE Song ===");
        List<Song> active = songService.getAllActiveSongs();
        printSongTable("----- Active Songs -----", active, "No active songs found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter song ID to delete: ");
        if (songService.deleteSong(id)) {
            System.out.println("Song ID " + id + " deleted successfully!");
        } else {
            System.out.println("No song deleted (check ID or linked records).");
        }
    }

    public void promptArchiveSong() {
        System.out.println("\n=== ARCHIVE Song ===");
        List<Song> active = songService.getAllActiveSongs();
        printSongTable("----- Active Songs -----", active, "No active songs found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter song ID to archive: ");
        if (songService.archiveSong(id)) {
            System.out.println("Song ID " + id + " archived successfully!");
        } else {
            System.out.println("No song archived (check ID or input).");
        }
    }

    public void promptRestoreSong() {
        System.out.println("\n=== RESTORE Song ===");
        List<Song> archived = songService.getAllArchivedSongs();
        if (archived == null || archived.isEmpty()) {
            System.out.println("There are no archived songs to restore.");
            return;
        }
        printSongTable("----- Archived Songs -----", archived, "No archived songs found.");

        int id = promptForInt("Enter song ID to restore: ");
        if (songService.restoreSong(id)) {
            System.out.println("Song ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived song restored (check ID or input).");
        }
    }

    public void promptSearchSongs() {
        System.out.println("\n=== SEARCH Songs ===");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<Song> matches = songService.searchSongs(keyword);
        printSongTable("----- Search Results (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active songs found.");
    }

    private void printSongTable(String header, List<Song> songs, String emptyMessage) {
        String border = "+------+---------------------------+--------------+--------+----------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-12s | %-6s | %-20s |%n", "ID", "Title", "Genre", "Length", "Album");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-79s |%n", truncate(emptyMessage, 79));
            System.out.println(border);
            return;
        }

        for (Song song : songs) {
            System.out.printf("| %-4d | %-25s | %-12s | %-6s | %-20s |%n",
                    song.getId(),
                    truncate(song.getTitle(), 25),
                    truncate(song.getGenre(), 12),
                    truncate(song.getLength(), 6),
                    truncate(song.getAlbumName(), 20));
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