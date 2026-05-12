package org.museum.dao;

import org.museum.db.DatabaseConnection;
import org.museum.model.Artifact;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ArtifactDAO {

    private static final Logger LOGGER = Logger.getLogger(ArtifactDAO.class.getName());

    private static final String BASE_SELECT =
            "SELECT a.artifact_id, a.title, a.description, a.medium, a.dimensions, " +
                    "       a.origin_country, a.creation_year, a.acquisition_date, " +
                    "       a.condition_status, a.is_on_display, a.estimated_value, " +
                    "       a.image_url, a.artist_id, a.collection_id, " +
                    "       CONCAT(ar.first_name, ' ', ar.last_name) AS artist_name, " +
                    "       c.name AS collection_name " +
                    "FROM Artifact a " +
                    "LEFT JOIN Artist     ar ON a.artist_id     = ar.artist_id " +
                    "LEFT JOIN Collection c  ON a.collection_id = c.collection_id ";

    public boolean insert(Artifact artifact) {
        final String sql =
                "INSERT INTO Artifact " +
                        "(title, description, medium, dimensions, origin_country, creation_year, " +
                        " acquisition_date, condition_status, is_on_display, estimated_value, " +
                        " image_url, artist_id, collection_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindArtifactParams(ps, artifact);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) artifact.setArtifactId(keys.getInt(1));
                }
                LOGGER.info("Artifact inserted: " + artifact.getTitle()
                        + " (id=" + artifact.getArtifactId() + ")");
                return true;
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to insert artifact: " + artifact.getTitle(), e);
        }
        return false;
    }

    public List<Artifact> findAll() {
        List<Artifact> list = new ArrayList<>();
        final String sql = BASE_SELECT + "ORDER BY a.title";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch all artifacts.", e);
        }
        return list;
    }

    public Artifact findById(int id) {
        final String sql = BASE_SELECT + "WHERE a.artifact_id = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch artifact id=" + id, e);
        }
        return null;
    }

    public List<Artifact> searchByTitle(String keyword) {
        List<Artifact> list = new ArrayList<>();
        final String sql = BASE_SELECT + "WHERE a.title LIKE ? ORDER BY a.title";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Search failed for keyword: " + keyword, e);
        }
        return list;
    }

    public boolean update(Artifact artifact) {
        final String sql =
                "UPDATE Artifact SET " +
                        "title = ?, description = ?, medium = ?, dimensions = ?, " +
                        "origin_country = ?, creation_year = ?, acquisition_date = ?, " +
                        "condition_status = ?, is_on_display = ?, estimated_value = ?, " +
                        "image_url = ?, artist_id = ?, collection_id = ? " +
                        "WHERE artifact_id = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindArtifactParams(ps, artifact);
            ps.setInt(14, artifact.getArtifactId());  // WHERE clause

            int rows = ps.executeUpdate();
            if (rows > 0) {
                LOGGER.info("Artifact updated: id=" + artifact.getArtifactId());
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update artifact id=" + artifact.getArtifactId(), e);
        }
        return false;
    }

    public boolean delete(int artifactId) {
        final String sql = "DELETE FROM Artifact WHERE artifact_id = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, artifactId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                LOGGER.info("Artifact deleted: id=" + artifactId);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete artifact id=" + artifactId, e);
        }
        return false;
    }

    private void bindArtifactParams(PreparedStatement ps, Artifact a) throws SQLException {
        ps.setString(1, a.getTitle());
        setNullableString(ps, 2, a.getDescription());
        setNullableString(ps, 3, a.getMedium());
        setNullableString(ps, 4, a.getDimensions());
        setNullableString(ps, 5, a.getOriginCountry());

        if (a.getCreationYear() != null)
            ps.setInt(6, a.getCreationYear());
        else
            ps.setNull(6, Types.SMALLINT);

        if (a.getAcquisitionDate() != null)
            ps.setDate(7, Date.valueOf(a.getAcquisitionDate()));
        else
            ps.setNull(7, Types.DATE);

        ps.setString(8, a.getConditionStatus() != null ? a.getConditionStatus() : "Good");
        ps.setBoolean(9, a.isOnDisplay());

        if (a.getEstimatedValue() != null)
            ps.setBigDecimal(10, a.getEstimatedValue());
        else
            ps.setNull(10, Types.DECIMAL);

        setNullableString(ps, 11, a.getImageUrl());

        if (a.getArtistId() != null && a.getArtistId() > 0)
            ps.setInt(12, a.getArtistId());
        else
            ps.setNull(12, Types.INTEGER);

        if (a.getCollectionId() != null && a.getCollectionId() > 0)
            ps.setInt(13, a.getCollectionId());
        else
            ps.setNull(13, Types.INTEGER);
    }

    private Artifact mapRow(ResultSet rs) throws SQLException {
        Artifact a = new Artifact();
        a.setArtifactId(rs.getInt("artifact_id"));
        a.setTitle(rs.getString("title"));
        a.setDescription(rs.getString("description"));
        a.setMedium(rs.getString("medium"));
        a.setDimensions(rs.getString("dimensions"));
        a.setOriginCountry(rs.getString("origin_country"));

        int year = rs.getInt("creation_year");
        a.setCreationYear(rs.wasNull() ? null : year);

        Date acqDate = rs.getDate("acquisition_date");
        a.setAcquisitionDate(acqDate != null ? acqDate.toLocalDate() : null);

        a.setConditionStatus(rs.getString("condition_status"));
        a.setOnDisplay(rs.getBoolean("is_on_display"));
        a.setEstimatedValue(rs.getBigDecimal("estimated_value"));
        a.setImageUrl(rs.getString("image_url"));

        int artistId = rs.getInt("artist_id");
        a.setArtistId(rs.wasNull() ? null : artistId);

        int collectionId = rs.getInt("collection_id");
        a.setCollectionId(rs.wasNull() ? null : collectionId);

        a.setArtistName(rs.getString("artist_name"));
        a.setCollectionName(rs.getString("collection_name"));

        return a;
    }

    private void setNullableString(PreparedStatement ps, int idx, String val) throws SQLException {
        if (val != null && !val.isBlank()) ps.setString(idx, val);
        else ps.setNull(idx, Types.VARCHAR);
    }
}