package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.SongRepository;

import java.util.ArrayList;
import java.util.List;

public class SongServiceImpl implements SongService {
    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MAX_GENRE_LENGTH = 50;
    private static final int MAX_LENGTH_CHARS = 10;
    private static final String LENGTH_REGEX = "\\d{1,7}:[0-5]\\d";

    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;

    public SongServiceImpl(SongRepository songRepository) {
        this(songRepository, null);
    }

    public SongServiceImpl(SongRepository songRepository, AlbumRepository albumRepository) {
        this.songRepository = songRepository;
        this.albumRepository = albumRepository;
    }

    @Override
    public List<Song> getAllActiveSongs() {
        List<Song> songs = songRepository.findAllActive();
        return songs != null ? songs : new ArrayList<>();
    }

    @Override
    public List<Song> getAllArchivedSongs() {
        List<Song> songs = songRepository.findAllArchived();
        return songs != null ? songs : new ArrayList<>();
    }

    @Override
    public Song getSongById(int id) {
        if (!isValidId(id, "Song")) {
            return null;
        }
        return songRepository.findById(id);
    }

    @Override
    public boolean createSong(String title, String genre, String length, int albumId) {
        if (!isValidSongInput(title, genre, length, albumId)) {
            return false;
        }
        return songRepository.save(new Song(title.trim(), genre.trim(), length.trim(), albumId));
    }

    @Override
    public boolean updateSong(int id, String title, String genre, String length, int albumId) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        if (!isValidSongInput(title, genre, length, albumId)) {
            return false;
        }
        return songRepository.update(new Song(id, title.trim(), genre.trim(), length.trim(), albumId));
    }

    @Override
    public boolean deleteSong(int id) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        return songRepository.deleteById(id);
    }

    @Override
    public boolean archiveSong(int id) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        return songRepository.archiveById(id);
    }

    @Override
    public boolean restoreSong(int id) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        return songRepository.restoreById(id);
    }

    @Override
    public List<Song> searchSongs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        List<Song> matches = songRepository.searchByTitle(keyword.trim());
        return matches != null ? matches : new ArrayList<>();
    }

    private boolean isValidId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " ID must be greater than 0.");
            return false;
        }
        return true;
    }

    private boolean isValidSongInput(String title, String genre, String length, int albumId) {
        if (title == null || title.trim().isEmpty()) {
            System.out.println("Validation Error: Song title cannot be blank.");
            return false;
        }
        if (title.trim().length() > MAX_TITLE_LENGTH) {
            System.out.println("Validation Error: Song title cannot exceed " + MAX_TITLE_LENGTH + " characters.");
            return false;
        }
        if (genre == null || genre.trim().isEmpty()) {
            System.out.println("Validation Error: Genre cannot be blank.");
            return false;
        }
        if (genre.trim().length() > MAX_GENRE_LENGTH) {
            System.out.println("Validation Error: Genre cannot exceed " + MAX_GENRE_LENGTH + " characters.");
            return false;
        }
        if (length == null || length.trim().isEmpty()) {
            System.out.println("Validation Error: Length cannot be blank.");
            return false;
        }
        String trimmedLength = length.trim();
        if (trimmedLength.length() > MAX_LENGTH_CHARS || !trimmedLength.matches(LENGTH_REGEX)) {
            System.out.println("Validation Error: Length must be in M:SS format (e.g., 3:45).");
            return false;
        }
        if (albumId <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return false;
        }
        if (albumRepository != null && albumRepository.findById(albumId) == null) {
            System.out.println("Validation Error: Album with ID " + albumId + " does not exist (or is archived).");
            return false;
        }
        return true;
    }
}