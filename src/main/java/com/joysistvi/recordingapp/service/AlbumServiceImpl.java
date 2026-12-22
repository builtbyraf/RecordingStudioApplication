package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.ArtistRepository;

import java.util.ArrayList;
import java.util.List;

public class AlbumServiceImpl implements AlbumService {
    private static final int MIN_YEAR = 1900;
    private static final int MAX_YEAR = 2100;
    private static final int MAX_NAME_LENGTH = 100;

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    public AlbumServiceImpl(AlbumRepository albumRepository) {
        this(albumRepository, null);
    }

    public AlbumServiceImpl(AlbumRepository albumRepository, ArtistRepository artistRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Album> getAllActiveAlbums() {
        List<Album> albums = albumRepository.findAllActive();
        return albums != null ? albums : new ArrayList<>();
    }

    @Override
    public List<Album> getAllArchivedAlbums() {
        List<Album> albums = albumRepository.findAllArchived();
        return albums != null ? albums : new ArrayList<>();
    }

    @Override
    public Album getAlbumById(int id) {
        if (!isValidId(id, "Album")) {
            return null;
        }
        return albumRepository.findById(id);
    }

    @Override
    public boolean createAlbum(String name, int year, int artistId) {
        if (!isValidAlbumInput(name, year, artistId)) {
            return false;
        }
        return albumRepository.save(new Album(name.trim(), year, artistId));
    }

    @Override
    public boolean updateAlbum(int id, String name, int year, int artistId) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        if (!isValidAlbumInput(name, year, artistId)) {
            return false;
        }
        return albumRepository.update(new Album(id, name.trim(), year, artistId));
    }

    @Override
    public boolean deleteAlbum(int id) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        return albumRepository.deleteById(id);
    }

    @Override
    public boolean archiveAlbum(int id) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        return albumRepository.archiveById(id);
    }

    @Override
    public boolean restoreAlbum(int id) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        return albumRepository.restoreById(id);
    }

    @Override
    public List<Album> searchAlbums(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        List<Album> matches = albumRepository.searchByName(keyword.trim());
        return matches != null ? matches : new ArrayList<>();
    }

    private boolean isValidId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " ID must be greater than 0.");
            return false;
        }
        return true;
    }

    private boolean isValidAlbumInput(String name, int year, int artistId) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Album name cannot be blank.");
            return false;
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            System.out.println("Validation Error: Album name cannot exceed " + MAX_NAME_LENGTH + " characters.");
            return false;
        }
        if (year < MIN_YEAR || year > MAX_YEAR) {
            System.out.println("Validation Error: Year must be between " + MIN_YEAR + " and " + MAX_YEAR + ".");
            return false;
        }
        if (artistId <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return false;
        }
        if (artistRepository != null && artistRepository.findById(artistId) == null) {
            System.out.println("Validation Error: Artist with ID " + artistId + " does not exist (or is archived).");
            return false;
        }
        return true;
    }
}