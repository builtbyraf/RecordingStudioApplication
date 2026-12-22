package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Album;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlbumRepositoryImpl implements AlbumRepository {

    private static final String SELECT_ACTIVE_BASE =
            "SELECT al.id, al.name, al.`year`, al.artist_id, ar.name AS artist_name, al.is_archived " +
                    "FROM albums al " +
                    "INNER JOIN artists ar ON al.artist_id = ar.id AND ar.is_archived = 0 ";

    private static final String SELECT_ALL_BASE =
            "SELECT al.id, al.name, al.`year`, al.artist_id, ar.name AS artist_name, al.is_archived " +
                    "FROM albums al " +
                    "LEFT JOIN artists ar ON al.artist_id = ar.id ";

    private final DbConnection dbConnection;

    public AlbumRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private Album mapRow(ResultSet rs) throws SQLException {
        return new Album(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("year"),
                rs.getInt("artist_id"),
                rs.getString("artist_name"),
                rs.getInt("is_archived") == 1
        );
    }

    private List<Album> queryList(String sql, String label, String param) {
        List<Album> albums = new ArrayList<>();

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(sql)) {

            if (param != null) {
                prep.setString(1, param);
            }

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    albums.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (" + label + "): " + e.getMessage());
        }
        return albums;
    }

    @Override
    public List<Album> findAllActive() {
        return queryList(SELECT_ACTIVE_BASE + "WHERE al.is_archived = 0 ORDER BY al.id ASC",
                "findAllActive", null);
    }

    @Override
    public List<Album> findAllArchived() {
        return queryList(SELECT_ALL_BASE + "WHERE al.is_archived = 1 ORDER BY al.id ASC",
                "findAllArchived", null);
    }

    @Override
    public boolean save(Album album) {
        String query = "INSERT INTO albums (name, `year`, artist_id) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, album.getName());
            prep.setInt(2, album.getYear());
            prep.setInt(3, album.getArtistId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Cannot save album: duplicate album entry.");
            } else {
                System.out.println("Repository Error (save): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean update(Album album) {
        String query = "UPDATE albums SET name = ?, `year` = ?, artist_id = ? WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, album.getName());
            prep.setInt(2, album.getYear());
            prep.setInt(3, album.getArtistId());
            prep.setInt(4, album.getId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String query = "DELETE FROM albums WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Cannot delete album: songs are still linked to this album. Archive it or delete its songs first.");
            } else {
                System.out.println("Repository Error (deleteById): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        return executeById("UPDATE albums SET is_archived = 1 WHERE id = ? AND is_archived = 0", id, "archiveById");
    }

    @Override
    public boolean restoreById(int id) {
        return executeById("UPDATE albums SET is_archived = 0 WHERE id = ? AND is_archived = 1", id, "restoreById");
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
    public List<Album> searchByName(String keyword) {
        return queryList(SELECT_ACTIVE_BASE + "WHERE al.is_archived = 0 AND al.name LIKE ? ORDER BY al.id ASC",
                "searchByName", "%" + keyword + "%");
    }

    @Override
    public Album findById(int id) {
        String query = SELECT_ACTIVE_BASE + "WHERE al.id = ? AND al.is_archived = 0";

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
}