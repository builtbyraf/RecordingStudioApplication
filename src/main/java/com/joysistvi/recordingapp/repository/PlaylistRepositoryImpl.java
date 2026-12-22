package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {

    private static final String SELECT_BASE =
            "SELECT p.id, p.name, p.user_id, u.username AS username, p.is_archived " +
                    "FROM playlists p " +
                    "LEFT JOIN users u ON p.user_id = u.id ";

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private Playlist mapPlaylistRow(ResultSet rs) throws SQLException {
        return new Playlist(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getInt("is_archived") == 1
        );
    }

    private Song mapSongRow(ResultSet rs) throws SQLException {
        return new Song(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getString("length"),
                rs.getInt("album_id"),
                rs.getString("album_name"),
                rs.getInt("is_archived") == 1
        );
    }

    private List<Playlist> queryList(String sql, String label, String param) {
        List<Playlist> playlists = new ArrayList<>();

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(sql)) {

            if (param != null) {
                prep.setString(1, param);
            }

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapPlaylistRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (" + label + "): " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public List<Playlist> findAllActive() {
        return queryList(SELECT_BASE + "WHERE p.is_archived = 0 ORDER BY p.id ASC",
                "findAllActive", null);
    }

    @Override
    public List<Playlist> findAllArchived() {
        return queryList(SELECT_BASE + "WHERE p.is_archived = 1 ORDER BY p.id ASC",
                "findAllArchived", null);
    }

    @Override
    public List<Playlist> findByUserId(int userId) {
        List<Playlist> playlists = new ArrayList<>();
        String query = SELECT_BASE + "WHERE p.user_id = ? AND p.is_archived = 0 ORDER BY p.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, userId);
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapPlaylistRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByUserId): " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public Playlist findById(int id) {
        String query = SELECT_BASE + "WHERE p.id = ? AND p.is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    return mapPlaylistRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findById): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean save(Playlist playlist) {
        String query = "INSERT INTO playlists (name, user_id) VALUES (?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {
        String query = "UPDATE playlists SET name = ?, user_id = ? WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            prep.setInt(3, playlist.getId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String query = "DELETE FROM playlists WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Cannot delete playlist: remove its songs first or archive it.");
            } else {
                System.out.println("Repository Error (deleteById): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        return executeById("UPDATE playlists SET is_archived = 1 WHERE id = ? AND is_archived = 0", id, "archiveById");
    }

    @Override
    public boolean restoreById(int id) {
        return executeById("UPDATE playlists SET is_archived = 0 WHERE id = ? AND is_archived = 1", id, "restoreById");
    }

    private boolean executeById(String query, int id, String label) {
        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (" + label + "): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Playlist> searchByName(String keyword) {
        return queryList(SELECT_BASE + "WHERE p.is_archived = 0 AND p.name LIKE ? ORDER BY p.id ASC",
                "searchByName", "%" + keyword + "%");
    }

    @Override
    public List<Song> findSongsByPlaylistId(int playlistId) {
        List<Song> songs = new ArrayList<>();
        String query = "SELECT s.id, s.title, s.genre, s.`length`, s.album_id, al.name AS album_name, s.is_archived " +
                "FROM playlist_songs ps " +
                "JOIN songs s ON ps.song_id = s.id " +
                "LEFT JOIN albums al ON s.album_id = al.id " +
                "LEFT JOIN artists ar ON al.artist_id = ar.id " +
                "WHERE ps.playlist_id = ? " +
                "AND s.is_archived = 0 " +
                "AND (al.id IS NULL OR al.is_archived = 0) " +
                "AND (ar.id IS NULL OR ar.is_archived = 0) " +
                "ORDER BY s.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapSongRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findSongsByPlaylistId): " + e.getMessage());
        }
        return songs;
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        String query = "INSERT INTO playlist_songs (playlist_id, song_id) VALUES (?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            prep.setInt(2, songId);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Song is already in this playlist.");
            } else {
                System.out.println("Repository Error (addSongToPlaylist): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean removeSongsFromPlaylist(int playlistId, int songId) {
        String query = "DELETE FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            prep.setInt(2, songId);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (removeSongsFromPlaylist): " + e.getMessage());
            return false;
        }
    }
}