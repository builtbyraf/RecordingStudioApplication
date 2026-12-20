package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;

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

    private Playlist mapRow(ResultSet rs) throws SQLException {
        return new Playlist(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("user_id"),
                rs.getString("username"),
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
                    playlists.add(mapRow(rs));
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
        String query = "UPDATE playlists SET name = ?, user_id = ? WHERE id = ?";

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
        return executeById("DELETE FROM playlists WHERE id = ?", id, "deleteById");
    }

    @Override
    public boolean archiveById(int id) {
        return executeById("UPDATE playlists SET is_archived = 1 WHERE id = ?", id, "archiveById");
    }

    @Override
    public boolean restoreById(int id) {
        return executeById("UPDATE playlists SET is_archived = 0 WHERE id = ?", id, "restoreById");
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
}