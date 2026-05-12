package org.museum.dao;

import org.museum.db.DatabaseConnection;
import org.museum.model.Exhibition;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ExhibitionDAO {

    private static final Logger LOGGER = Logger.getLogger(ExhibitionDAO.class.getName());

    private static final String BASE_SELECT =
            "SELECT e.exhibition_id, e.title, e.description, e.location, " +
                    "       e.start_date, e.end_date, e.ticket_price, e.max_capacity, " +
                    "       e.organizer_id, e.status, " +
                    "       u.full_name AS organizer_name " +
                    "FROM Exhibition e " +
                    "LEFT JOIN User u ON e.organizer_id = u.user_id ";

    public boolean insert(Exhibition ex) {
        final String sql =
                "INSERT INTO Exhibition " +
                        "(title, description, location, start_date, end_date, " +
                        " ticket_price, max_capacity, organizer_id, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindParams(ps, ex);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) ex.setExhibitionId(keys.getInt(1));
                }
                LOGGER.info("Exhibition inserted: " + ex.getTitle()
                        + " (id=" + ex.getExhibitionId() + ")");
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to insert exhibition: " + ex.getTitle(), e);
        }
        return false;
    }

    public List<Exhibition> findAll() {
        List<Exhibition> list = new ArrayList<>();
        final String sql = BASE_SELECT + "ORDER BY e.start_date DESC";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch all exhibitions.", e);
        }
        return list;
    }

    public Exhibition findById(int id) {
        final String sql = BASE_SELECT + "WHERE e.exhibition_id = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch exhibition id=" + id, e);
        }
        return null;
    }

    public List<Exhibition> findByStatus(String status) {
        List<Exhibition> list = new ArrayList<>();
        final String sql = BASE_SELECT + "WHERE e.status = ? ORDER BY e.start_date DESC";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to filter exhibitions by status: " + status, e);
        }
        return list;
    }

    public boolean update(Exhibition ex) {
        final String sql =
                "UPDATE Exhibition SET " +
                        "title = ?, description = ?, location = ?, start_date = ?, end_date = ?, " +
                        "ticket_price = ?, max_capacity = ?, organizer_id = ?, status = ? " +
                        "WHERE exhibition_id = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, ex);
            ps.setInt(10, ex.getExhibitionId());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                LOGGER.info("Exhibition updated: id=" + ex.getExhibitionId());
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update exhibition id=" + ex.getExhibitionId(), e);
        }
        return false;
    }

    public boolean delete(int exhibitionId) {
        final String sql = "DELETE FROM Exhibition WHERE exhibition_id = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exhibitionId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                LOGGER.info("Exhibition deleted: id=" + exhibitionId);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete exhibition id=" + exhibitionId, e);
        }
        return false;
    }

    private void bindParams(PreparedStatement ps, Exhibition ex) throws SQLException {
        ps.setString(1, ex.getTitle());

        if (ex.getDescription() != null && !ex.getDescription().isBlank())
            ps.setString(2, ex.getDescription());
        else
            ps.setNull(2, Types.VARCHAR);

        if (ex.getLocation() != null && !ex.getLocation().isBlank())
            ps.setString(3, ex.getLocation());
        else
            ps.setNull(3, Types.VARCHAR);

        ps.setDate(4, Date.valueOf(ex.getStartDate()));
        ps.setDate(5, Date.valueOf(ex.getEndDate()));
        ps.setBigDecimal(6, ex.getTicketPrice());

        if (ex.getMaxCapacity() != null && ex.getMaxCapacity() > 0)
            ps.setInt(7, ex.getMaxCapacity());
        else
            ps.setNull(7, Types.INTEGER);

        if (ex.getOrganizerId() != null && ex.getOrganizerId() > 0)
            ps.setInt(8, ex.getOrganizerId());
        else
            ps.setNull(8, Types.INTEGER);

        ps.setString(9, ex.getStatus() != null ? ex.getStatus() : "Planned");
    }

    private Exhibition mapRow(ResultSet rs) throws SQLException {
        Exhibition ex = new Exhibition();
        ex.setExhibitionId(rs.getInt("exhibition_id"));
        ex.setTitle(rs.getString("title"));
        ex.setDescription(rs.getString("description"));
        ex.setLocation(rs.getString("location"));

        Date sd = rs.getDate("start_date");
        ex.setStartDate(sd != null ? sd.toLocalDate() : null);

        Date ed = rs.getDate("end_date");
        ex.setEndDate(ed != null ? ed.toLocalDate() : null);

        ex.setTicketPrice(rs.getBigDecimal("ticket_price"));

        int cap = rs.getInt("max_capacity");
        ex.setMaxCapacity(rs.wasNull() ? null : cap);

        int orgId = rs.getInt("organizer_id");
        ex.setOrganizerId(rs.wasNull() ? null : orgId);

        ex.setStatus(rs.getString("status"));
        ex.setOrganizerName(rs.getString("organizer_name"));
        return ex;
    }
}