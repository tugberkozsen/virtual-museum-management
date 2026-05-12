package org.museum.dao;
public final class ReportQueries {

    private ReportQueries() {}

    public static final String EXHIBITION_REVENUE_REPORT = """
        SELECT
            e.exhibition_id,
            e.title                                              AS exhibition_title,
            e.status,
            e.start_date,
            e.end_date,
            COALESCE(u.full_name, '—')                          AS organizer_name,
            e.max_capacity,

            COUNT(CASE WHEN t.payment_status = 'Paid'
                       THEN t.ticket_id END)                    AS paid_tickets,
            COALESCE(
                SUM(CASE WHEN t.payment_status = 'Paid'
                         THEN t.amount_paid ELSE 0 END), 0)     AS gross_revenue,

            (SELECT COALESCE(SUM(r.amount_paid), 0)
               FROM Ticket r
              WHERE r.exhibition_id = e.exhibition_id
                AND r.payment_status = 'Refunded')              AS total_refunds,

            COALESCE(
                SUM(CASE WHEN t.payment_status = 'Paid'
                         THEN t.amount_paid ELSE 0 END), 0)
            - (SELECT COALESCE(SUM(r.amount_paid), 0)
                 FROM Ticket r
                WHERE r.exhibition_id = e.exhibition_id
                  AND r.payment_status = 'Refunded')            AS net_revenue,

            ROUND(
                AVG(CASE WHEN t.payment_status = 'Paid'
                         THEN t.amount_paid END), 2)            AS avg_ticket_paid,

            COUNT(DISTINCT CASE WHEN t.payment_status = 'Paid'
                                THEN t.visitor_id END)          AS unique_visitors,

            ROUND(
                100.0 * COUNT(CASE WHEN t.payment_status = 'Paid'
                                   THEN t.ticket_id END)
                / NULLIF(e.max_capacity, 0), 1)                 AS occupancy_pct,

            COUNT(DISTINCT ea.artifact_id)                      AS artifact_count

        FROM Exhibition e
        LEFT JOIN Ticket            t  ON e.exhibition_id = t.exhibition_id
        LEFT JOIN User              u  ON e.organizer_id  = u.user_id
        LEFT JOIN Exhibition_Artifact ea ON e.exhibition_id = ea.exhibition_id
        GROUP BY
            e.exhibition_id, e.title, e.status, e.start_date, e.end_date,
            u.full_name, e.max_capacity
        ORDER BY net_revenue DESC, e.start_date DESC
        """;

    public static final String[] REVENUE_COLUMNS = {
            "ID", "Exhibition", "Status", "Start", "End", "Organiser",
            "Capacity", "Paid Tickets", "Gross Revenue ($)", "Total Refunds ($)",
            "Net Revenue ($)", "Avg Paid ($)", "Unique Visitors",
            "Occupancy (%)", "Artifacts Shown"
    };

    public static final String TOP_RESTORATION_COST_REPORT = """
        SELECT
            a.artifact_id,
            a.title                                              AS artifact_title,
            CONCAT(ar.first_name, ' ', ar.last_name)            AS artist_name,
            c.name                                               AS collection_name,
            a.condition_status                                   AS current_condition,
            IF(a.is_on_display, 'Yes', 'No')                    AS on_display,
            a.estimated_value,

            COUNT(rest.restoration_id)                           AS restoration_count,
            COALESCE(SUM(rest.cost), 0)                         AS total_cost,
            ROUND(AVG(rest.cost), 2)                            AS avg_cost_per_session,
            MIN(rest.start_date)                                 AS first_restoration,
            MAX(rest.start_date)                                 AS last_restoration,

            lo.outcome                                           AS latest_outcome,

            ROUND(
                100.0 * COALESCE(SUM(rest.cost), 0)
                / NULLIF(a.estimated_value, 0), 2)              AS cost_to_value_pct

        FROM Artifact a
        INNER JOIN Restoration rest ON a.artifact_id = rest.artifact_id

        LEFT JOIN (
            SELECT
                r2.artifact_id,
                r2.outcome
            FROM Restoration r2
            INNER JOIN (
                SELECT artifact_id, MAX(start_date) AS max_date
                FROM   Restoration
                GROUP  BY artifact_id
            ) latest ON r2.artifact_id = latest.artifact_id
                     AND r2.start_date = latest.max_date
            WHERE r2.restoration_id = (
                SELECT MAX(r3.restoration_id)
                FROM   Restoration r3
                WHERE  r3.artifact_id = r2.artifact_id
                  AND  r3.start_date  = latest.max_date
            )
        ) lo ON a.artifact_id = lo.artifact_id

        LEFT JOIN Artist     ar ON a.artist_id     = ar.artist_id
        LEFT JOIN Collection c  ON a.collection_id = c.collection_id

        GROUP BY
            a.artifact_id, a.title, ar.first_name, ar.last_name,
            c.name, a.condition_status, a.is_on_display,
            a.estimated_value, lo.outcome

        HAVING COUNT(rest.restoration_id) > 0
        ORDER BY total_cost DESC
        LIMIT 5
        """;

    public static final String[] RESTORATION_COLUMNS = {
            "ID", "Artifact", "Artist", "Collection", "Condition",
            "On Display", "Est. Value ($)", "Sessions", "Total Cost ($)",
            "Avg Cost/Session ($)", "First Restoration", "Last Restoration",
            "Latest Outcome", "Cost-to-Value (%)"
    };

    public static final String COLLECTION_PERFORMANCE_REPORT = """
        SELECT
            col.collection_id,
            col.name                                             AS collection_name,
            col.theme,
            COALESCE(cu.full_name, '—')                         AS curator_name,
            IF(col.is_public, 'Public', 'Private')              AS visibility,

            COUNT(DISTINCT a.artifact_id)                        AS total_artifacts,
            SUM(IF(a.is_on_display, 1, 0))                      AS on_display_count,
            ROUND(COALESCE(SUM(a.estimated_value), 0), 2)       AS total_value,
            ROUND(COALESCE(AVG(a.estimated_value), 0), 2)       AS avg_value,

            COUNT(DISTINCT a.artist_id)                          AS distinct_artists,

            (SELECT ar2.nationality
               FROM Artist ar2
               JOIN Artifact a2 ON a2.artist_id = ar2.artist_id
              WHERE a2.collection_id = col.collection_id
                AND ar2.nationality IS NOT NULL
              GROUP BY ar2.nationality
              ORDER BY COUNT(*) DESC
              LIMIT 1)                                           AS dominant_nationality,

            COUNT(DISTINCT ea.exhibition_id)                     AS exhibition_count,

            COALESCE(
                SUM(DISTINCT rev.paid_revenue), 0)               AS exhibition_revenue,

            COALESCE(SUM(rest.cost), 0)                         AS restoration_cost,
            COUNT(DISTINCT rest.restoration_id)                  AS restoration_sessions

        FROM Collection col

        LEFT JOIN User          cu   ON col.curator_id     = cu.user_id

        LEFT JOIN Artifact       a   ON a.collection_id   = col.collection_id

        LEFT JOIN Artist         ar  ON a.artist_id       = ar.artist_id

        LEFT JOIN Exhibition_Artifact ea ON a.artifact_id = ea.artifact_id

        LEFT JOIN Exhibition     ex  ON ea.exhibition_id  = ex.exhibition_id

        LEFT JOIN (
            SELECT
                t.exhibition_id,
                SUM(t.amount_paid)  AS paid_revenue
            FROM Ticket t
            WHERE t.payment_status = 'Paid'
            GROUP BY t.exhibition_id
        ) rev ON ex.exhibition_id   = rev.exhibition_id

        LEFT JOIN Restoration    rest ON a.artifact_id    = rest.artifact_id

        GROUP BY
            col.collection_id, col.name, col.theme,
            cu.full_name, col.is_public

        ORDER BY total_value DESC, total_artifacts DESC
        """;

    public static final String[] COLLECTION_COLUMNS = {
            "ID", "Collection", "Theme", "Curator", "Visibility",
            "Artifacts", "On Display", "Total Value ($)", "Avg Value ($)",
            "Artists", "Top Nationality", "Exhibitions",
            "Exhibition Revenue ($)", "Restoration Cost ($)", "Rest. Sessions"
    };
}