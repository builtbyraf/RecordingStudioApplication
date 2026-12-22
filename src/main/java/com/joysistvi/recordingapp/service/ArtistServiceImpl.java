package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.repository.ArtistRepository;

import java.util.ArrayList;
import java.util.List;

public class ArtistServiceImpl implements ArtistService {
    private static final int MAX_NAME_LENGTH = 50;

    private final ArtistRepository artistRepository;

    public ArtistServiceImpl(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Artist> getAllActiveArtists() {
        List<Artist> artists = artistRepository.findAllActive();
        return artists != null ? artists : new ArrayList<>();
    }

    @Override
    public List<Artist> getAllArchivedArtists() {
        List<Artist> artists = artistRepository.findAllArchived();
        return artists != null ? artists : new ArrayList<>();
    }

    @Override
    public boolean createArtist(String name) {
        if (!isValidName(name)) {
            return false;
        }
        return artistRepository.save(new Artist(name.trim()));
    }

    @Override
    public boolean updateArtist(int id, String name) {
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return false;
        }
        if (!isValidName(name)) {
            return false;
        }
        return artistRepository.update(new Artist(id, name.trim()));
    }

    @Override
    public boolean deleteArtist(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return false;
        }
        return artistRepository.deleteById(id);
    }

    @Override
    public boolean archiveArtist(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return false;
        }
        return artistRepository.archiveById(id);
    }

    @Override
    public boolean restoreArtist(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return false;
        }
        return artistRepository.restoreById(id);
    }

    @Override
    public List<Artist> searchArtists(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        List<Artist> matches = artistRepository.searchByName(keyword.trim());
        return matches != null ? matches : new ArrayList<>();
    }

    @Override
    public Artist getArtistById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return null;
        }
        return artistRepository.findById(id);
    }

    private boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Artist name cannot be blank.");
            return false;
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            System.out.println("Validation Error: Artist name cannot exceed " + MAX_NAME_LENGTH + " characters.");
            return false;
        }
        return true;
    }
}