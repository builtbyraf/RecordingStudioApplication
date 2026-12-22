package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Delete Playlist Permanently");
            System.out.println("0. Back to Dashboard");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    displayAllPlaylists();
                    pressEnterToContinue();
                }
                case 2 -> {
                    clearScreen();
                    promptCreatePlaylist();
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                }
                case 4 -> {
                    clearScreen();
                    promptSearchPlaylists();
                    pressEnterToContinue();
                }
                case 5 -> {
                    clearScreen();
                    promptArchivePlaylist();
                    pressEnterToContinue();
                }
                case 6 -> {
                    clearScreen();
                    promptRestorePlaylist();
                    pressEnterToContinue();
                }
                case 7 -> {
                    clearScreen();
                    promptDeletePlaylist();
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

    public void handleUserMenu(int userId) {
        while (true) {
            clearScreen();
            System.out.println("\n=== MY PLAYLISTS ===");
            System.out.println("1. View My Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Rename Playlist");
            System.out.println("4. Delete Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    handleViewUserPlaylists(userId);
                    pressEnterToContinue();
                }
                case 2 -> {
                    clearScreen();
                    System.out.print("Enter playlist name: ");
                    String name = scanner.nextLine();
                    if (playlistService.createPlaylist(name, userId)) {
                        System.out.println("Playlist '" + name.trim() + "' created successfully!");
                    } else {
                        System.out.println("Failed to create playlist.");
                    }
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    promptRenameUserPlaylist(userId);
                    pressEnterToContinue();
                }
                case 4 -> {
                    clearScreen();
                    promptDeleteUserPlaylist(userId);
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

    public void handleViewUserPlaylists(int userId) {
        List<Playlist> playlists = playlistService.getPlaylistsByUser(userId);
        printPlaylistTable("----- My Playlists -----", playlists, "You have no active playlists yet.");
        if (playlists == null || playlists.isEmpty()) {
            return;
        }

        int playlistId = promptForOptionalInt("Enter playlist ID to view songs (press Enter to skip): ", -1);
        if (playlistId <= 0) {
            return;
        }

        Playlist selected = findInList(playlists, playlistId);
        if (selected == null) {
            System.out.println("Playlist not found in your active playlists.");
            return;
        }
        printSongListTable("----- Songs in '" + selected.getName() + "' -----",
                playlistService.getSongsInPlaylist(selected.getId()));
    }

    public void handleManageSongsInPlaylist(int userId) {
        List<Playlist> playlists = playlistService.getPlaylistsByUser(userId);
        printPlaylistTable("----- My Playlists -----", playlists, "You have no active playlists yet.");
        if (playlists == null || playlists.isEmpty()) {
            pressEnterToContinue();
            return;
        }

        int playlistId = promptForInt("Select playlist ID: ");
        Playlist selected = findInList(playlists, playlistId);
        if (selected == null) {
            System.out.println("Playlist not found in your active playlists.");
            pressEnterToContinue();
            return;
        }

        while (true) {
            clearScreen();
            System.out.println("\n=== MANAGE SONGS: " + selected.getName() + " ===");
            printSongListTable("----- Current Songs -----", playlistService.getSongsInPlaylist(selected.getId()));
            System.out.println("1. Add Song");
            System.out.println("2. Remove Song");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    if (songService == null) {
                        System.out.println("Song catalog is unavailable.");
                        pressEnterToContinue();
                        break;
                    }
                    List<Song> songs = songService.getAllActiveSongs();
                    printSongListTable("----- Available Active Songs -----", songs);
                    if (songs == null || songs.isEmpty()) {
                        pressEnterToContinue();
                        break;
                    }
                    int songId = promptForInt("Enter song ID to add: ");
                    if (playlistService.addSongToPlaylist(selected.getId(), songId)) {
                        System.out.println("Song added to playlist!");
                    } else {
                        System.out.println("Failed to add song.");
                    }
                    pressEnterToContinue();
                }
                case 2 -> {
                    clearScreen();
                    List<Song> currentSongs = playlistService.getSongsInPlaylist(selected.getId());
                    printSongListTable("----- Songs in Playlist -----", currentSongs);
                    if (currentSongs == null || currentSongs.isEmpty()) {
                        pressEnterToContinue();
                        break;
                    }
                    int songId = promptForInt("Enter song ID to remove: ");
                    if (playlistService.removeSongFromPlaylist(selected.getId(), songId)) {
                        System.out.println("Song removed from playlist!");
                    } else {
                        System.out.println("Failed to remove song (check ID).");
                    }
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

    public void displayAllPlaylists() {
        printPlaylistTable("----- Active Playlists -----", playlistService.getAllActivePlaylists(),
                "No active playlists found.");
    }

    public void displayArchivedPlaylists() {
        printPlaylistTable("----- Archived Playlists -----", playlistService.getAllArchivedPlaylists(),
                "No archived playlists found.");
    }

    public void promptCreatePlaylist() {
        System.out.println("\n=== CREATE Playlist ===");
        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Enter owner user ID: ");

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist '" + name.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    public void promptUpdatePlaylist() {
        System.out.println("\n=== UPDATE Playlist ===");
        List<Playlist> active = playlistService.getAllActivePlaylists();
        printPlaylistTable("----- Active Playlists -----", active, "No active playlists found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter playlist ID to update: ");
        Playlist current = findInList(active, id);
        if (current == null) {
            System.out.println("Playlist not found in the active list.");
            return;
        }

        System.out.print("Enter new playlist name (press Enter to keep current [" + current.getName() + "]): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = current.getName();
        }

        int userId = promptForOptionalInt("Enter new owner user ID (press Enter to keep current ["
                + current.getUserId() + "]): ", current.getUserId());

        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist updated successfully!");
            displayAllPlaylists();
        } else {
            System.out.println("No playlist updated (check ID or input).");
        }
    }

    private void promptRenameUserPlaylist(int userId) {
        List<Playlist> playlists = playlistService.getPlaylistsByUser(userId);
        printPlaylistTable("----- My Playlists -----", playlists, "You have no active playlists to rename.");
        if (playlists == null || playlists.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter playlist ID to rename: ");
        Playlist current = findInList(playlists, id);
        if (current == null) {
            System.out.println("Playlist not found in your active playlists.");
            return;
        }

        System.out.print("Enter new name (press Enter to keep [" + current.getName() + "]): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = current.getName();
        }

        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist renamed successfully!");
        } else {
            System.out.println("Failed to rename playlist.");
        }
    }

    private void promptDeleteUserPlaylist(int userId) {
        List<Playlist> playlists = playlistService.getPlaylistsByUser(userId);
        printPlaylistTable("----- My Playlists -----", playlists, "You have no active playlists to delete.");
        if (playlists == null || playlists.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter playlist ID to delete: ");
        Playlist current = findInList(playlists, id);
        if (current == null) {
            System.out.println("Playlist not found in your active playlists.");
            return;
        }

        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist '" + current.getName() + "' deleted!");
        } else {
            System.out.println("Failed to delete playlist.");
        }
    }

    public void promptDeletePlaylist() {
        System.out.println("\n=== DELETE Playlist ===");
        List<Playlist> active = playlistService.getAllActivePlaylists();
        printPlaylistTable("----- Active Playlists -----", active, "No active playlists found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter playlist ID to permanently delete: ");
        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist ID " + id + " deleted permanently!");
        } else {
            System.out.println("No playlist deleted (check ID or linked records).");
        }
    }

    public void promptArchivePlaylist() {
        System.out.println("\n=== ARCHIVE Playlist ===");
        List<Playlist> active = playlistService.getAllActivePlaylists();
        printPlaylistTable("----- Active Playlists -----", active, "No active playlists found.");
        if (active == null || active.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter playlist ID to archive: ");
        if (playlistService.archivePlaylist(id)) {
            System.out.println("Playlist ID " + id + " archived successfully!");
        } else {
            System.out.println("No playlist archived (check ID or input).");
        }
    }

    public void promptRestorePlaylist() {
        System.out.println("\n=== RESTORE Playlist ===");
        List<Playlist> archived = playlistService.getAllArchivedPlaylists();
        if (archived == null || archived.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return;
        }
        printPlaylistTable("----- Archived Playlists -----", archived, "No archived playlists found.");

        int id = promptForInt("Enter playlist ID to restore: ");
        if (playlistService.restorePlaylist(id)) {
            System.out.println("Playlist ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived playlist restored (check ID or input).");
        }
    }

    public void promptSearchPlaylists() {
        System.out.println("\n=== SEARCH Playlists ===");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<Playlist> matches = playlistService.searchPlaylists(keyword);
        printPlaylistTable("----- Search Results (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active playlists found.");
    }

    private Playlist findInList(List<Playlist> playlists, int id) {
        if (playlists == null) {
            return null;
        }
        for (Playlist playlist : playlists) {
            if (playlist.getId() == id) {
                return playlist;
            }
        }
        return null;
    }

    private void printPlaylistTable(String header, List<Playlist> playlists, String emptyMessage) {
        String border = "+------+---------------------------+---------+---------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-7s | %-25s |%n", "ID", "Playlist Name", "User ID", "Owner");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-70s |%n", truncate(emptyMessage, 70));
            System.out.println(border);
            return;
        }

        for (Playlist playlist : playlists) {
            System.out.printf("| %-4d | %-25s | %-7d | %-25s |%n",
                    playlist.getId(),
                    truncate(playlist.getName(), 25),
                    playlist.getUserId(),
                    truncate(playlist.getUsername(), 25));
        }
        System.out.println(border);
    }

    private void printSongListTable(String header, List<Song> songs) {
        String border = "+------+---------------------------+--------------+--------+----------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-12s | %-6s | %-20s |%n", "ID", "Title", "Genre", "Length", "Album");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-79s |%n", truncate("No songs found.", 79));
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