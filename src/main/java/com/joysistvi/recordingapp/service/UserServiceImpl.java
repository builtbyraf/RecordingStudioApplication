package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.List;

public class UserServiceImpl implements UserService {
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_EMAIL_LENGTH = 100;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getAllActiveUsers() {
        return userRepository.findAllActive();
    }

    @Override
    public List<User> getAllArchivedUsers() {
        return userRepository.findAllArchived();
    }

    @Override
    public boolean createUser(String username, String rawPassword, String email) {
        if (!isValidUserProfile(username, email)) {
            return false;
        }
        String trimmedPassword = rawPassword == null ? "" : rawPassword.trim();
        if (trimmedPassword.length() < MIN_PASSWORD_LENGTH) {
            System.out.println("Validation Error: Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            return false;
        }
        String trimmedUsername = username.trim();
        if (userRepository.findByUsername(trimmedUsername) != null) {
            System.out.println("Validation Error: Username already exists.");
            return false;
        }

        String hashedPassword = BCrypt.hashpw(trimmedPassword, BCrypt.gensalt());
        User user = new User(trimmedUsername, hashedPassword, email.trim(), "USER");
        return userRepository.save(user);
    }

    @Override
    public boolean updateUser(int id, String username, String rawPassword, String email, String role) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        if (!isValidUserProfile(username, email)) {
            return false;
        }
        String normalizedRole = role == null ? "" : role.trim().toUpperCase();
        if (!normalizedRole.equals("ADMIN") && !normalizedRole.equals("USER")) {
            System.out.println("Validation Error: Role must be ADMIN or USER.");
            return false;
        }

        User existing = userRepository.findById(id);
        if (existing == null) {
            System.out.println("Validation Error: Active user not found.");
            return false;
        }

        String trimmedUsername = username.trim();
        User usernameOwner = userRepository.findByUsername(trimmedUsername);
        if (usernameOwner != null && usernameOwner.getId() != id) {
            System.out.println("Validation Error: Username already exists.");
            return false;
        }

        String passwordToStore = existing.getPassword();
        String trimmedPassword = rawPassword == null ? "" : rawPassword.trim();
        if (!trimmedPassword.isEmpty() && !trimmedPassword.equals(existing.getPassword())) {
            if (trimmedPassword.length() < MIN_PASSWORD_LENGTH) {
                System.out.println("Validation Error: Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
                return false;
            }
            passwordToStore = BCrypt.hashpw(trimmedPassword, BCrypt.gensalt());
        }

        User user = new User(id, trimmedUsername, passwordToStore, email.trim(), normalizedRole);
        return userRepository.update(user);
    }

    @Override
    public boolean deleteUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.deleteById(id);
    }

    @Override
    public boolean archiveUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.archiveById(id);
    }

    @Override
    public boolean restoreUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.restoreById(id);
    }

    @Override
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        List<User> results = userRepository.searchByUsername(keyword.trim());
        return results != null ? results : new ArrayList<>();
    }

    @Override
    public User loginUser(String username, String rawPassword) {
        String trimmedUsername = username == null ? "" : username.trim();
        String trimmedPassword = rawPassword == null ? "" : rawPassword.trim();
        if (trimmedUsername.isEmpty() || trimmedPassword.isEmpty()) {
            System.out.println("Validation Error: Username and password are required.");
            return null;
        }

        User existing = userRepository.findByUsername(trimmedUsername);
        if (existing == null || existing.getPassword() == null) {
            return null;
        }

        try {
            if (BCrypt.checkpw(trimmedPassword, existing.getPassword())) {
                return existing;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Login Error: Account password hash is invalid. Please update it in Users Management.");
        }
        return null;
    }

    @Override
    public User findById(int id) {
        if (id <= 0) {
            return null;
        }
        return userRepository.findById(id);
    }

    private boolean isValidUserProfile(String username, String email) {
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedUsername.isEmpty()) {
            System.out.println("Validation Error: Username cannot be blank.");
            return false;
        }
        if (trimmedUsername.length() > MAX_USERNAME_LENGTH) {
            System.out.println("Validation Error: Username cannot exceed " + MAX_USERNAME_LENGTH + " characters.");
            return false;
        }

        String trimmedEmail = email == null ? "" : email.trim();
        if (trimmedEmail.isEmpty() || !trimmedEmail.matches(EMAIL_REGEX)) {
            System.out.println("Validation Error: Please enter a valid email address.");
            return false;
        }
        if (trimmedEmail.length() > MAX_EMAIL_LENGTH) {
            System.out.println("Validation Error: Email cannot exceed " + MAX_EMAIL_LENGTH + " characters.");
            return false;
        }
        return true;
    }
}