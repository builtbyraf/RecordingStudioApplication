package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.UserService;

import java.util.List;
import java.util.Scanner;

public class UserView {
    private final UserService userService;
    private final Scanner scanner;

    public UserView(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n=== USERS MANAGEMENT ===");
            System.out.println("1. View All Active Users");
            System.out.println("2. Create User");
            System.out.println("3. Update User");
            System.out.println("4. Search Users");
            System.out.println("5. Archive User");
            System.out.println("6. Restore User");
            System.out.println("7. Delete User");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    displayAllUsers();
                    pressEnterToContinue();
                }
                case 2 -> {
                    clearScreen();
                    promptCreateUser();
                    pressEnterToContinue();
                }
                case 3 -> {
                    clearScreen();
                    promptUpdateUser();
                    pressEnterToContinue();
                }
                case 4 -> {
                    clearScreen();
                    promptSearchUsers();
                    pressEnterToContinue();
                }
                case 5 -> {
                    clearScreen();
                    promptArchiveUser();
                    pressEnterToContinue();
                }
                case 6 -> {
                    clearScreen();
                    promptRestoreUser();
                    pressEnterToContinue();
                }
                case 7 -> {
                    clearScreen();
                    promptDeleteUser();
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

    public User promptLogin() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User loggedIn = userService.loginUser(username, password);
        if (loggedIn != null) {
            System.out.println("Login successful! Welcome, " + loggedIn.getUsername() + " (" + loggedIn.getRole() + ").");
            return loggedIn;
        }

        System.out.println("Login failed: Invalid username or password.");
        return null;
    }

    public void promptCreateUser() {
        System.out.println("\n=== CREATE / REGISTER USER ===");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password (min 6 chars): ");
        String password = scanner.nextLine();

        boolean created = userService.createUser(username, password, email);
        if (created) {
            System.out.println("User '" + username.trim() + "' registered successfully!");
        } else {
            System.out.println("Failed to create/register user.");
        }
    }

    public void displayAllUsers() {
        printUserTable("----- Active Users -----", userService.getAllActiveUsers(), "No active users found.");
    }

    public void promptUpdateUser() {
        System.out.println("\n=== UPDATE USER ===");
        List<User> activeUsers = userService.getAllActiveUsers();
        printUserTable("----- Active Users -----", activeUsers, "No active users found.");
        if (activeUsers == null || activeUsers.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter User ID to update: ");
        User existingUser = userService.findById(id);

        if (existingUser == null) {
            System.out.println("User with ID " + id + " not found.");
            return;
        }

        String username = promptOptionalString("Username", existingUser.getUsername());
        String email = promptOptionalString("Email", existingUser.getEmail());
        String role = promptOptionalString("Role (ADMIN/USER)", existingUser.getRole());

        System.out.print("Password (Enter to keep current): ");
        String rawPassword = scanner.nextLine().trim();

        boolean updated = userService.updateUser(id, username, rawPassword, email, role);
        if (updated) {
            System.out.println("User updated successfully.");
            displayAllUsers();
        } else {
            System.out.println("User update failed.");
        }
    }

    public void promptSearchUsers() {
        System.out.println("\n=== SEARCH USERS ===");
        System.out.print("Enter username keyword: ");
        String keyword = scanner.nextLine();

        List<User> matches = userService.searchUsers(keyword);
        printUserTable("----- Search Users (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active users found.");
    }

    public void promptArchiveUser() {
        System.out.println("\n=== ARCHIVE USER ===");
        List<User> activeUsers = userService.getAllActiveUsers();
        printUserTable("----- Active Users -----", activeUsers, "No active users found.");
        if (activeUsers == null || activeUsers.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter user ID to archive: ");
        boolean archived = userService.archiveUser(id);
        if (archived) {
            System.out.println("User ID " + id + " archived successfully!");
        } else {
            System.out.println("No user archived (check ID or input).");
        }
    }

    public void promptRestoreUser() {
        System.out.println("\n=== RESTORE USER ===");
        List<User> archivedUsers = userService.getAllArchivedUsers();
        printUserTable("----- Archived Users -----", archivedUsers, "No archived users found.");
        if (archivedUsers == null || archivedUsers.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter user ID to restore: ");
        boolean restored = userService.restoreUser(id);
        if (restored) {
            System.out.println("User ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived user restored (check ID or input).");
        }
    }

    public void promptDeleteUser() {
        System.out.println("\n=== DELETE USER ===");
        List<User> activeUsers = userService.getAllActiveUsers();
        printUserTable("----- Active Users -----", activeUsers, "No active users found.");
        if (activeUsers == null || activeUsers.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter user ID to permanently delete: ");
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            System.out.println("User ID " + id + " deleted successfully!");
        } else {
            System.out.println("No user deleted (check ID or linked playlists).");
        }
    }

    private void printUserTable(String header, List<User> users, String emptyMessage) {
        String border = "+------+--------------------+----------------------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-26s | %-10s |%n", "ID", "Username", "Email", "Role");
        System.out.println(border);

        if (users == null || users.isEmpty()) {
            String message = (emptyMessage != null && !emptyMessage.isEmpty())
                    ? emptyMessage
                    : "No users found.";
            System.out.printf("| %-67s |%n", truncate(message, 67));
            System.out.println(border);
            return;
        }

        for (User user : users) {
            String username = user.getUsername() != null ? user.getUsername() : "";
            String email = user.getEmail() != null ? user.getEmail() : "";
            String role = user.getRole() != null ? user.getRole() : "";

            System.out.printf("| %-4d | %-18s | %-26s | %-10s |%n",
                    user.getId(),
                    truncate(username, 18),
                    truncate(email, 26),
                    truncate(role, 10));
        }

        System.out.println(border);
    }

    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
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

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}