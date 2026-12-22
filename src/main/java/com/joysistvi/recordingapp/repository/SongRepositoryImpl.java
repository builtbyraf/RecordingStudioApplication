package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongRepositoryImpl implements SongRepository {

    private static final String SELECT_ACTIVE_BASE =
            "SELECT s.id, s.title, s.genre, s.`length`, s.album_id, al.name AS album_name, s.is_archived " +
                    "FROM songs s " +
                    "INNER JOIN albums al ON s.album_id = al.id AND al.is_archived = 0 " +
                    "INNER JOIN artists ar ON al.artist_id = ar.id AND ar.is_archived = 0 ";

    private static final String SELECT_ALL_BASE =
            "SELECT s.id, s.title, s.genre, s.`length`, s.album_id, al.name AS album_name, s.is_archived " +
                    "FROM songs s " +
                    "LEFT JOIN albums al ON s.album_id = al.id ";

    private final DbConnection dbConnection;

    public SongRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private Song mapRow(ResultSet rs) throws SQLException {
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

    private List<Song> queryList(String sql, String label, String param) {
        List<Song> songs = new ArrayList<>();

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(sql)) {

            if (param != null) {
                prep.setString(1, param);
            }

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (" + label + "): " + e.getMessage());
        }
        return songs;
    }

    @Override
    public List<Song> findAllActive() {
        return queryList(SELECT_ACTIVE_BASE + "WHERE s.is_archived = 0 ORDER BY s.id ASC",
                "findAllActive", null);
    }

    @Override
    public List<Song> findAllArchived() {
        return queryList(SELECT_ALL_BASE + "WHERE s.is_archived = 1 ORDER BY s.id ASC",
                "findAllArchived", null);
    }

    @Override
    public Song findById(int id) {
        String query = SELECT_ACTIVE_BASE + "WHERE s.id = ? AND s.is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findById): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean save(Song song) {
        String query = "INSERT INTO songs (title, genre, `length`, album_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, song.getTitle());
            prep.setString(2, song.getGenre());
            prep.setString(3, song.getLength());
            prep.setInt(4, song.getAlbumId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Cannot save song: duplicate song entry.");
            } else {
                System.out.println("Repository Error (save): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean update(Song song) {
        String query = "UPDATE songs SET title = ?, genre = ?, `length` = ?, album_id = ? WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, song.getTitle());
            prep.setString(2, song.getGenre());
            prep.setString(3, song.getLength());
            prep.setInt(4, song.getAlbumId());
            prep.setInt(5, song.getId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String query = "DELETE FROM songs WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Cannot delete song: it is still referenced by playlists or other records. Archive it instead.");
            } else {
                System.out.println("Repository Error (deleteById): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        return executeById("UPDATE songs SET is_archived = 1 WHERE id = ? AND is_archived = 0", id, "archiveById");
    }

    @Override
    public boolean restoreById(int id) {
        return executeById("UPDATE songs SET is_archived = 0 WHERE id = ? AND is_archived = 1", id, "restoreById");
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
    public List<Song> searchByTitle(String keyword) {
        return queryList(SELECT_ACTIVE_BASE + "WHERE s.is_archived = 0 AND s.title LIKE ? ORDER BY s.id ASC",
                "searchByTitle", "%" + keyword + "%");
    }
}