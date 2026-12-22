package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.PlaylistRepository;

import java.util.ArrayList;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private static final int MAX_NAME_LENGTH = 100;

    private final PlaylistRepository playlistRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
    }

    @Override
    public List<Playlist> getAllActivePlaylists() {
        return playlistRepository.findAllActive();
    }

    @Override
    public List<Playlist> getAllArchivedPlaylists() {
        return playlistRepository.findAllArchived();
    }

    @Override
    public List<Playlist> getPlaylistsByUser(int userId) {
        if (!isValidId(userId, "User")) {
            return new ArrayList<>();
        }
        List<Playlist> playlists = playlistRepository.findByUserId(userId);
        return playlists != null ? playlists : new ArrayList<>();
    }

    @Override
    public Playlist findById(int id) {
        if (!isValidId(id, "Playlist")) {
            return null;
        }
        return playlistRepository.findById(id);
    }

    @Override
    public boolean createPlaylist(String name, int userId) {
        if (!isValidName(name) || !isValidId(userId, "User")) {
            return false;
        }
        return playlistRepository.save(new Playlist(name.trim(), userId));
    }

    @Override
    public boolean updatePlaylist(int id, String name, int userId) {
        if (!isValidId(id, "Playlist") || !isValidName(name) || !isValidId(userId, "User")) {
            return false;
        }
        return playlistRepository.update(new Playlist(id, name.trim(), userId));
    }

    @Override
    public boolean deletePlaylist(int id) {
        if (!isValidId(id, "Playlist")) {
            return false;
        }
        return playlistRepository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        if (!isValidId(id, "Playlist")) {
            return false;
        }
        return playlistRepository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        if (!isValidId(id, "Playlist")) {
            return false;
        }
        return playlistRepository.restoreById(id);
    }

    @Override
    public List<Playlist> searchPlaylists(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        List<Playlist> results = playlistRepository.searchByName(keyword.trim());
        return results != null ? results : new ArrayList<>();
    }

    @Override
    public List<Song> getSongsInPlaylist(int playlistId) {
        if (!isValidId(playlistId, "Playlist")) {
            return new ArrayList<>();
        }
        List<Song> songs = playlistRepository.findSongsByPlaylistId(playlistId);
        return songs != null ? songs : new ArrayList<>();
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        if (!isValidId(playlistId, "Playlist") || !isValidId(songId, "Song")) {
            return false;
        }
        return playlistRepository.addSongToPlaylist(playlistId, songId);
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        if (!isValidId(playlistId, "Playlist") || !isValidId(songId, "Song")) {
            return false;
        }
        return playlistRepository.removeSongsFromPlaylist(playlistId, songId);
    }

    private boolean isValidId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " ID must be greater than 0.");
            return false;
        }
        return true;
    }

    private boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Playlist name cannot be blank.");
            return false;
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            System.out.println("Validation Error: Playlist name cannot exceed " + MAX_NAME_LENGTH + " characters.");
            return false;
        }
        return true;
    }
}