package org.museum.ui.admin;

import org.museum.dao.ReportDAO;
import org.museum.dao.ReportDAO.ReportResult;
import org.museum.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ReportingDashboard extends JPanel {

    private static final Logger LOGGER = Logger.getLogger(ReportingDashboard.class.getName());

    private static final Color CLR_HEADER_BG   = new Color( 15,  23,  42);
    private static final Color CLR_ACCENT      = new Color(212, 175,  55);
    private static final Color CLR_BG          = new Color(248, 247, 243);
    private static final Color CLR_CARD_BG     = Color.WHITE;
    private static final Color CLR_LABEL       = new Color( 30,  41,  59);
    private static final Color CLR_MUTED       = new Color(100, 116, 139);
    private static final Color CLR_BORDER      = new Color(203, 213, 225);
    private static final Color CLR_TABLE_HDR   = new Color( 30,  41,  59);
    private static final Color CLR_TABLE_ALT   = new Color(241, 245, 249);
    private static final Color CLR_STATUS_OK   = new Color( 22, 163,  74);
    private static final Color CLR_STATUS_ERR  = new Color(220,  38,  38);
    private static final Color CLR_STATUS_INF  = new Color( 37,  99, 235);
    private static final Color CLR_BTN_PRIMARY = new Color(212, 175,  55);
    private static final Color CLR_BTN_SEC     = new Color( 71,  85, 105);

    private static final Color[] KPI_ACCENTS = {
            new Color(212, 175,  55),   // gold   – revenue
            new Color( 37,  99, 235),   // blue
            new Color( 22, 163,  74),   // green
            new Color(220,  38,  38),   // red    – restoration
            new Color(139,  92, 246),   // purple
            new Color( 20, 184, 166),   // teal
    };

    private static final Font FONT_HEADER      = new Font("Georgia",   Font.BOLD,  20);
    private static final Font FONT_SECTION     = new Font("Georgia",   Font.BOLD,  15);
    private static final Font FONT_KPI_VALUE   = new Font("Georgia",   Font.BOLD,  22);
    private static final Font FONT_KPI_LABEL   = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font FONT_TABLE       = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HDR   = new Font("SansSerif", Font.BOLD,  13);
    private static final Font FONT_BTN         = new Font("SansSerif", Font.BOLD,  12);
    private static final Font FONT_STATUS      = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_TAB         = new Font("SansSerif", Font.BOLD,  13);

    private final ReportDAO dao  = new ReportDAO();
    private final User      user;

    private final JLabel[]  globalKpiValues = new JLabel[6];

    private JLabel statusRevenue, statusRestoration, statusCollection;

    public ReportingDashboard(User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 0));
        setBackground(CLR_BG);

        add(buildHeader(),     BorderLayout.NORTH);
        add(buildTabPane(),    BorderLayout.CENTER);
        add(buildStatusBar(),  BorderLayout.SOUTH);

        loadGlobalKpis();
    }

    private JPanel buildHeader() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(CLR_HEADER_BG);

        JPanel titleRow = new JPanel(new BorderLayout(16, 0));
        titleRow.setBackground(CLR_HEADER_BG);
        titleRow.setBorder(new EmptyBorder(16, 20, 12, 20));

        JLabel title = new JLabel("📊  Admin Analytics Dashboard");
        title.setFont(FONT_HEADER);
        title.setForeground(CLR_ACCENT);
        titleRow.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Logged in as: " + user.getFullName()
                + "  ·  " + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(148, 163, 184));
        titleRow.add(subtitle, BorderLayout.EAST);
        outer.add(titleRow, BorderLayout.NORTH);

        String[] kpiLabels = {
                "Total Artifacts", "Total Exhibitions",
                "All-Time Net Revenue", "Active Restorations",
                "Registered Users", "Public Collections"
        };

        JPanel kpiStrip = new JPanel(new GridLayout(1, 6, 1, 0));
        kpiStrip.setBackground(new Color(10, 18, 35));
        kpiStrip.setBorder(new MatteBorder(1, 0, 0, 0, new Color(30, 41, 59)));

        for (int i = 0; i < kpiLabels.length; i++) {
            JPanel card = buildGlobalKpiCard(kpiLabels[i], "—", KPI_ACCENTS[i], i);
            kpiStrip.add(card);
        }
        outer.add(kpiStrip, BorderLayout.SOUTH);
        return outer;
    }

    private JPanel buildGlobalKpiCard(String label, String value, Color accent, int idx) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(new Color(22, 30, 50));
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 0, 1, new Color(30, 41, 59)),
                new EmptyBorder(12, 14, 12, 14)));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(0, 3));
        card.add(accentBar, BorderLayout.NORTH);

        JLabel valLabel = new JLabel(value, SwingConstants.LEFT);
        valLabel.setFont(FONT_KPI_VALUE);
        valLabel.setForeground(accent);
        globalKpiValues[idx] = valLabel;
        card.add(valLabel, BorderLayout.CENTER);

        JLabel lbl = new JLabel(label.toUpperCase(), SwingConstants.LEFT);
        lbl.setFont(FONT_KPI_LABEL);
        lbl.setForeground(new Color(148, 163, 184));
        card.add(lbl, BorderLayout.SOUTH);

        return card;
    }

    private void loadGlobalKpis() {
        new SwingWorker<Map<String, String>, Void>() {
            protected Map<String, String> doInBackground() { return dao.fetchGlobalKpis(); }
            protected void done() {
                try {
                    Map<String, String> kpis = get();
                    int i = 0;
                    for (String v : kpis.values()) {
                        if (i < globalKpiValues.length) globalKpiValues[i++].setText(v);
                    }
                } catch (Exception ex) { /* silently skip */ }
            }
        }.execute();
    }

    private JTabbedPane buildTabPane() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(FONT_TAB);
        tabs.setBackground(CLR_BG);
        tabs.setBorder(new EmptyBorder(0, 0, 0, 0));

        tabs.addTab("💰  Exhibition Revenue",     buildRevenueTab());
        tabs.addTab("🔧  Restoration Costs",      buildRestorationTab());
        tabs.addTab("🏛  Collection Performance", buildCollectionTab());

        return tabs;
    }

    private JPanel buildRevenueTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(CLR_BG);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 8, 0));
        kpiRow.setBackground(CLR_BG);
        kpiRow.setBorder(new EmptyBorder(12, 16, 8, 16));
        panel.add(kpiRow, BorderLayout.NORTH);

        DefaultTableModel model   = buildTableModel();
        JTable            table   = buildStyledTable(model);
        JScrollPane       scroll  = styledScroll(table);

        BarChartPanel chart = new BarChartPanel("Net Revenue by Exhibition ($)");
        chart.setPreferredSize(new Dimension(0, 260));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll, chart);
        split.setDividerLocation(300);
        split.setDividerSize(5);
        split.setBackground(CLR_BG);
        panel.add(split, BorderLayout.CENTER);

        statusRevenue = new JLabel("Click Refresh to load data.");
        panel.add(buildReportToolbar(statusRevenue,
                () -> loadRevenueReport(model, chart, kpiRow),
                () -> exportCsv(model, "Revenue_Report")), BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> loadRevenueReport(model, chart, kpiRow));
        return panel;
    }

    private void loadRevenueReport(DefaultTableModel model,
                                   BarChartPanel chart,
                                   JPanel kpiRow) {
        setStatus(statusRevenue, "Loading exhibition revenue report…", CLR_STATUS_INF);
        new SwingWorker<ReportResult, Void>() {
            protected ReportResult doInBackground() { return dao.fetchRevenueReport(); }
            protected void done() {
                try {
                    ReportResult result = get();
                    populateTable(model, result);
                    updateKpiCards(kpiRow, result.kpis);

                    List<String> labels = new ArrayList<>();
                    List<Double> values = new ArrayList<>();
                    for (Object[] row : result.rows) {
                        String exTitle = String.valueOf(row[1]);
                        labels.add(exTitle.length() > 18
                                ? exTitle.substring(0, 16) + "…" : exTitle);
                        Object v = row[10];
                        values.add(v != null ? Double.parseDouble(v.toString()) : 0.0);
                    }
                    chart.setData(labels, values, "$");
                    setStatus(statusRevenue,
                            "Loaded " + result.rows.size() + " exhibitions.", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus(statusRevenue, "Error: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private JPanel buildRestorationTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(CLR_BG);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 8, 0));
        kpiRow.setBackground(CLR_BG);
        kpiRow.setBorder(new EmptyBorder(12, 16, 8, 16));
        panel.add(kpiRow, BorderLayout.NORTH);

        DefaultTableModel model  = buildTableModel();
        JTable            table  = buildStyledTable(model);
        JScrollPane       scroll = styledScroll(table);

        BarChartPanel chart = new BarChartPanel("Top 5 Artifacts — Total Restoration Cost ($)");
        chart.setPreferredSize(new Dimension(0, 260));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll, chart);
        split.setDividerLocation(300);
        split.setDividerSize(5);
        panel.add(split, BorderLayout.CENTER);

        statusRestoration = new JLabel("Click Refresh to load data.");
        panel.add(buildReportToolbar(statusRestoration,
                () -> loadRestorationReport(model, chart, kpiRow),
                () -> exportCsv(model, "Restoration_Report")), BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> loadRestorationReport(model, chart, kpiRow));
        return panel;
    }

    private void loadRestorationReport(DefaultTableModel model,
                                       BarChartPanel chart,
                                       JPanel kpiRow) {
        setStatus(statusRestoration, "Loading restoration cost report…", CLR_STATUS_INF);
        new SwingWorker<ReportResult, Void>() {
            protected ReportResult doInBackground() { return dao.fetchRestorationReport(); }
            protected void done() {
                try {
                    ReportResult result = get();
                    populateTable(model, result);
                    updateKpiCards(kpiRow, result.kpis);

                    List<String> labels = new ArrayList<>();
                    List<Double> values = new ArrayList<>();
                    for (Object[] row : result.rows) {
                        String name = String.valueOf(row[1]);
                        labels.add(name.length() > 18 ? name.substring(0, 16) + "…" : name);
                        Object v = row[8];
                        values.add(v != null ? Double.parseDouble(v.toString()) : 0.0);
                    }
                    chart.setData(labels, values, "$");
                    setStatus(statusRestoration,
                            "Loaded top " + result.rows.size() + " artifacts.", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus(statusRestoration, "Error: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private JPanel buildCollectionTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(CLR_BG);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 8, 0));
        kpiRow.setBackground(CLR_BG);
        kpiRow.setBorder(new EmptyBorder(12, 16, 8, 16));
        panel.add(kpiRow, BorderLayout.NORTH);

        DefaultTableModel model  = buildTableModel();
        JTable            table  = buildStyledTable(model);
        JScrollPane       scroll = styledScroll(table);

        BarChartPanel chart = new BarChartPanel("Total Portfolio Value by Collection ($)");
        chart.setPreferredSize(new Dimension(0, 260));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll, chart);
        split.setDividerLocation(300);
        split.setDividerSize(5);
        panel.add(split, BorderLayout.CENTER);

        statusCollection = new JLabel("Click Refresh to load data.");
        panel.add(buildReportToolbar(statusCollection,
                () -> loadCollectionReport(model, chart, kpiRow),
                () -> exportCsv(model, "Collection_Report")), BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> loadCollectionReport(model, chart, kpiRow));
        return panel;
    }

    private void loadCollectionReport(DefaultTableModel model,
                                      BarChartPanel chart,
                                      JPanel kpiRow) {
        setStatus(statusCollection, "Loading collection performance report…", CLR_STATUS_INF);
        new SwingWorker<ReportResult, Void>() {
            protected ReportResult doInBackground() { return dao.fetchCollectionReport(); }
            protected void done() {
                try {
                    ReportResult result = get();
                    populateTable(model, result);
                    updateKpiCards(kpiRow, result.kpis);

                    List<String> labels = new ArrayList<>();
                    List<Double> values = new ArrayList<>();
                    for (Object[] row : result.rows) {
                        String name = String.valueOf(row[1]);
                        labels.add(name.length() > 18 ? name.substring(0, 16) + "…" : name);
                        Object v = row[7];
                        values.add(v != null ? Double.parseDouble(v.toString()) : 0.0);
                    }
                    chart.setData(labels, values, "$");
                    setStatus(statusCollection,
                            "Loaded " + result.rows.size() + " collections.", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus(statusCollection, "Error: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private JPanel buildReportToolbar(JLabel statusLabel,
                                      Runnable onRefresh,
                                      Runnable onExport) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(new Color(30, 41, 59));
        bar.setBorder(new EmptyBorder(8, 16, 8, 16));

        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(new Color(148, 163, 184));
        bar.add(statusLabel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(new Color(30, 41, 59));

        JButton btnRefresh = makeButton("↺  Refresh", CLR_BTN_PRIMARY, CLR_HEADER_BG);
        btnRefresh.addActionListener(e -> onRefresh.run());
        btnPanel.add(btnRefresh);

        JButton btnExport = makeButton("⬇  Export CSV", CLR_BTN_SEC, Color.WHITE);
        btnExport.addActionListener(e -> onExport.run());
        btnPanel.add(btnExport);

        bar.add(btnPanel, BorderLayout.EAST);
        return bar;
    }

    private void updateKpiCards(JPanel kpiRow, Map<String, Object> kpis) {
        kpiRow.removeAll();
        int i = 0;
        for (Map.Entry<String, Object> entry : kpis.entrySet()) {
            kpiRow.add(buildReportKpiCard(
                    entry.getKey(),
                    String.valueOf(entry.getValue()),
                    KPI_ACCENTS[i % KPI_ACCENTS.length]));
            i++;
        }
        kpiRow.revalidate();
        kpiRow.repaint();
    }

    private JPanel buildReportKpiCard(String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CLR_CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_BORDER),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel stripe = new JPanel();
        stripe.setBackground(accent);
        stripe.setPreferredSize(new Dimension(4, 0));
        card.add(stripe, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(0, 4));
        content.setBackground(CLR_CARD_BG);
        content.setBorder(new EmptyBorder(0, 10, 0, 0));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(FONT_KPI_VALUE);
        valLbl.setForeground(accent);

        JLabel keyLbl = new JLabel(label.toUpperCase());
        keyLbl.setFont(FONT_KPI_LABEL);
        keyLbl.setForeground(CLR_MUTED);

        content.add(valLbl, BorderLayout.CENTER);
        content.add(keyLbl, BorderLayout.SOUTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private DefaultTableModel buildTableModel() {
        return new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_TABLE);
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(CLR_BORDER);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setSelectionBackground(new Color(212, 175, 55, 50));
        table.setSelectionForeground(CLR_LABEL);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HDR);
        header.setBackground(CLR_TABLE_HDR);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : CLR_TABLE_ALT);
                setBorder(new EmptyBorder(0, 8, 0, 8));

                if (val instanceof Number
                        || (val != null && val.toString().matches("^[$-]?[\\d,\\.]+%?$"))) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return this;
            }
        });

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model) {
            @Override
            public java.util.Comparator<?> getComparator(int column) {
                return (o1, o2) -> {
                    String s1 = o1 == null ? "" : o1.toString().trim();
                    String s2 = o2 == null ? "" : o2.toString().trim();
                    try {
                        if (s1.matches("^[$-]?\\s*[0-9].*") && s2.matches("^[$-]?\\s*[0-9].*")) {
                            String clean1 = s1.replace(".", "").replace(",", ".").replaceAll("[^0-9.-]", "");
                            String clean2 = s2.replace(".", "").replace(",", ".").replaceAll("[^0-9.-]", "");
                            return Double.compare(Double.parseDouble(clean1), Double.parseDouble(clean2));
                        }
                    } catch (Exception ignored) {}

                    return s1.compareToIgnoreCase(s2);
                };
            }
        };
        table.setRowSorter(sorter);

        return table;
    }

    private void populateTable(DefaultTableModel model, ReportResult result) {
        model.setColumnCount(0);
        model.setRowCount(0);
        for (String col : result.columns) model.addColumn(col);

        for (Object[] row : result.rows) model.addRow(row);
    }

    private JScrollPane styledScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return scroll;
    }

    private void exportCsv(DefaultTableModel model, String reportName) {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export. Please refresh first.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save " + reportName + " as CSV");
        fileChooser.setSelectedFile(new java.io.File(reportName + ".csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getParentFile(), file.getName() + ".csv");
            }

            try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {
                pw.write('\ufeff');

                for (int i = 0; i < model.getColumnCount(); i++) {
                    pw.print("\"" + model.getColumnName(i) + "\"");
                    if (i < model.getColumnCount() - 1) pw.print(",");
                }
                pw.println();

                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        Object val = model.getValueAt(i, j);
                        String text = val == null ? "" : val.toString().replace("\"", "\"\"");
                        pw.print("\"" + text + "\"");
                        if (j < model.getColumnCount() - 1) pw.print(",");
                    }
                    pw.println();
                }
                JOptionPane.showMessageDialog(this, "Report successfully saved to:\n" + file.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(22, 30, 50));
        bar.setBorder(new EmptyBorder(5, 16, 5, 16));
        JLabel lbl = new JLabel("Virtual Museum — Admin Reporting Dashboard  ·  All times local");
        lbl.setFont(FONT_STATUS);
        lbl.setForeground(new Color(71, 85, 105));
        bar.add(lbl, BorderLayout.WEST);
        return bar;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            final Color orig = bg;
            public void mouseEntered(MouseEvent e) { btn.setBackground(orig.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(orig); }
        });
        return btn;
    }

    private void setStatus(JLabel label, String text, Color color) {
        label.setText(text);
        label.setForeground(color);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            User adminUser = new User(1, "admin_eleanor", "Eleanor Voss",
                    "eleanor@museum.org", "Admin");

            JFrame frame = new JFrame("Museum — Admin Dashboard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1280, 820);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new ReportingDashboard(adminUser));
            frame.setVisible(true);
        });
    }
}