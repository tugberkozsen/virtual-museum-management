package org.museum.dao;

import org.museum.db.DatabaseConnection;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReportDAO {

    private static final Logger LOGGER = Logger.getLogger(ReportDAO.class.getName());

    public static class ReportResult {
        public final List<Object[]>         rows;
        public final Map<String, Object>    kpis;
        public final String[]               columns;

        public ReportResult(List<Object[]> rows,
                            Map<String, Object> kpis,
                            String[] columns) {
            this.rows    = rows;
            this.kpis    = kpis;
            this.columns = columns;
        }
    }

    public ReportResult fetchRevenueReport() {
        List<Object[]>      rows = new ArrayList<>();
        Map<String, Object> kpis = new LinkedHashMap<>();

        try (PreparedStatement ps = DatabaseConnection.getInstance()
                .getConnection()
                .prepareStatement(ReportQueries.EXHIBITION_REVENUE_REPORT);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            double totalNetRevenue   = 0;
            long   totalPaidTickets  = 0;
            double totalOccupancy    = 0;
            int    occupancyCount    = 0;
            String topExhibition     = "—";
            double topRevenue        = Double.NEGATIVE_INFINITY;

            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 1; i <= colCount; i++) row[i - 1] = rs.getObject(i);
                rows.add(row);

                // ── Accumulate KPIs ──
                double net = rs.getDouble("net_revenue");
                totalNetRevenue  += net;
                totalPaidTickets += rs.getLong("paid_tickets");

                Object occ = rs.getObject("occupancy_pct");
                if (occ != null) {
                    totalOccupancy += rs.getDouble("occupancy_pct");
                    occupancyCount++;
                }
                if (net > topRevenue) {
                    topRevenue    = net;
                    topExhibition = rs.getString("exhibition_title");
                }
            }

            kpis.put("Total Net Revenue",    String.format("$%,.2f", totalNetRevenue));
            kpis.put("Total Paid Tickets",   String.format("%,d",    totalPaidTickets));
            kpis.put("Avg Occupancy",        occupancyCount > 0
                    ? String.format("%.1f%%", totalOccupancy / occupancyCount) : "—");
            kpis.put("Top Exhibition",       topExhibition);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Revenue report query failed.", e);
        }

        return new ReportResult(rows, kpis, ReportQueries.REVENUE_COLUMNS);
    }

    public ReportResult fetchRestorationReport() {
        List<Object[]>      rows = new ArrayList<>();
        Map<String, Object> kpis = new LinkedHashMap<>();

        try (PreparedStatement ps = DatabaseConnection.getInstance()
                .getConnection()
                .prepareStatement(ReportQueries.TOP_RESTORATION_COST_REPORT);
             ResultSet rs = ps.executeQuery()) {

            int colCount = rs.getMetaData().getColumnCount();

            double totalSpend       = 0;
            double totalCostToVal   = 0;
            int    inProgressCount  = 0;
            String mostExpensive    = "—";
            double highestCost      = Double.NEGATIVE_INFINITY;

            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 1; i <= colCount; i++) row[i - 1] = rs.getObject(i);
                rows.add(row);

                double cost = rs.getDouble("total_cost");
                totalSpend += cost;

                Object ctv = rs.getObject("cost_to_value_pct");
                if (ctv != null) totalCostToVal += rs.getDouble("cost_to_value_pct");

                String outcome = rs.getString("latest_outcome");
                if ("In Progress".equals(outcome)) inProgressCount++;

                if (cost > highestCost) {
                    highestCost    = cost;
                    mostExpensive  = rs.getString("artifact_title");
                }
            }

            int count = rows.size();
            kpis.put("Most Expensive Artifact", mostExpensive);
            kpis.put("Total Spend (Top 5)",     String.format("$%,.2f", totalSpend));
            kpis.put("Avg Cost-to-Value",        count > 0
                    ? String.format("%.2f%%", totalCostToVal / count) : "—");
            kpis.put("Active Restorations",      String.valueOf(inProgressCount));

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Restoration report query failed.", e);
        }

        return new ReportResult(rows, kpis, ReportQueries.RESTORATION_COLUMNS);
    }

    public ReportResult fetchCollectionReport() {
        List<Object[]>      rows = new ArrayList<>();
        Map<String, Object> kpis = new LinkedHashMap<>();

        try (PreparedStatement ps = DatabaseConnection.getInstance()
                .getConnection()
                .prepareStatement(ReportQueries.COLLECTION_PERFORMANCE_REPORT);
             ResultSet rs = ps.executeQuery()) {

            int colCount = rs.getMetaData().getColumnCount();

            double totalPortfolioValue  = 0;
            double totalExhibitionRev   = 0;
            String richestCollection    = "—";
            double highestValue         = Double.NEGATIVE_INFINITY;
            String mostExhibited        = "—";
            int    mostExhibitions      = Integer.MIN_VALUE;

            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 1; i <= colCount; i++) row[i - 1] = rs.getObject(i);
                rows.add(row);

                double tv  = rs.getDouble("total_value");
                double rev = rs.getDouble("exhibition_revenue");
                int    ec  = rs.getInt("exhibition_count");

                totalPortfolioValue += tv;
                totalExhibitionRev  += rev;

                if (tv > highestValue) {
                    highestValue      = tv;
                    richestCollection = rs.getString("collection_name");
                }
                if (ec > mostExhibitions) {
                    mostExhibitions  = ec;
                    mostExhibited    = rs.getString("collection_name");
                }
            }

            kpis.put("Richest Collection",       richestCollection);
            kpis.put("Total Portfolio Value",    String.format("$%,.2f", totalPortfolioValue));
            kpis.put("Most Exhibited",           mostExhibited);
            kpis.put("Total Exhibition Revenue", String.format("$%,.2f", totalExhibitionRev));

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Collection report query failed.", e);
        }

        return new ReportResult(rows, kpis, ReportQueries.COLLECTION_COLUMNS);
    }

    public Map<String, String> fetchGlobalKpis() {
        Map<String, String> kpis = new LinkedHashMap<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String[][] queries = {
                { "Total Artifacts",
                        "SELECT COUNT(*) FROM Artifact" },
                { "Total Exhibitions",
                        "SELECT COUNT(*) FROM Exhibition" },
                { "All-Time Net Revenue",
                        "SELECT CONCAT('$', FORMAT(COALESCE(SUM(amount_paid),0),2)) " +
                                "FROM Ticket WHERE payment_status='Paid'" },
                { "Active Restorations",
                        "SELECT COUNT(*) FROM Restoration WHERE outcome='In Progress'" },
                { "Registered Users",
                        "SELECT COUNT(*) FROM User WHERE is_active=1" },
                { "Public Collections",
                        "SELECT COUNT(*) FROM Collection WHERE is_public=1" }
        };

        for (String[] pair : queries) {
            try (PreparedStatement ps = conn.prepareStatement(pair[1]);
                 ResultSet rs = ps.executeQuery()) {
                kpis.put(pair[0], rs.next() ? rs.getString(1) : "—");
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "KPI query failed: " + pair[0], e);
                kpis.put(pair[0], "ERR");
            }
        }
        return kpis;
    }
}