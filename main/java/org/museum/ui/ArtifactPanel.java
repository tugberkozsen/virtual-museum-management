package org.museum.ui;

import org.museum.dao.ArtifactDAO;
import org.museum.model.Artifact;
import org.museum.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ArtifactPanel extends JPanel {

    private static final Color CLR_BG         = new Color(248, 247, 243);
    private static final Color CLR_TOOLBAR    = new Color( 15,  23,  42);
    private static final Color CLR_ACCENT     = new Color(212, 175,  55);
    private static final Color CLR_BTN_ADD    = new Color( 22, 163,  74);
    private static final Color CLR_BTN_EDIT   = new Color( 37, 99, 235);
    private static final Color CLR_BTN_DEL    = new Color(220,  38,  38);
    private static final Color CLR_BTN_CLEAR  = new Color(100, 116, 139);
    private static final Color CLR_TABLE_HDR  = new Color( 30,  41,  59);
    private static final Color CLR_TABLE_ALT  = new Color(241, 245, 249);
    private static final Color CLR_LABEL      = new Color( 30,  41,  59);
    private static final Color CLR_BORDER     = new Color(203, 213, 225);
    private static final Color CLR_STATUS_OK  = new Color( 22, 163,  74);
    private static final Color CLR_STATUS_ERR = new Color(220,  38,  38);
    private static final Color CLR_STATUS_INF = new Color( 37,  99, 235);

    private static final Font FONT_PANEL_TITLE = new Font("Georgia",   Font.BOLD,  18);
    private static final Font FONT_SECTION     = new Font("SansSerif", Font.BOLD,  12);
    private static final Font FONT_LABEL       = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_FIELD       = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_BTN         = new Font("SansSerif", Font.BOLD,  12);
    private static final Font FONT_TABLE       = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HDR   = new Font("SansSerif", Font.BOLD,  13);
    private static final Font FONT_STATUS      = new Font("SansSerif", Font.PLAIN, 12);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] COL_NAMES = {
            "ID", "Title", "Medium", "Country", "Year",
            "Condition", "On Display", "Est. Value (USD)", "Artist", "Collection"
    };
    private static final int[] COL_WIDTHS = { 45, 200, 120, 90, 55, 110, 80, 130, 150, 150 };

    private final ArtifactDAO dao  = new ArtifactDAO();
    private int               selectedArtifactId = -1;
    private boolean           isEditMode         = false;

    private DefaultTableModel tableModel;
    private JTable            table;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JComboBox<String> conditionFilter;
    private JLabel     statusLabel;

    private JTextField  fTitle, fMedium, fDimensions, fCountry,
            fYear, fAcqDate, fArtistId, fCollectionId,
            fEstValue, fImageUrl;
    private JTextArea   fDescription;
    private JComboBox<String> fCondition;
    private JCheckBox   fOnDisplay;

    private JButton btnAdd, btnSave, btnDelete, btnClear;

    public ArtifactPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(CLR_BG);

        add(buildToolbar(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildTablePane(),
                buildFormPane());
        split.setDividerLocation(640);
        split.setDividerSize(6);
        split.setBackground(CLR_BG);
        add(split, BorderLayout.CENTER);

        add(buildStatusBar(), BorderLayout.SOUTH);

        loadTableData();
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(CLR_TOOLBAR);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("🏺  Artifact Management");
        title.setFont(FONT_PANEL_TITLE);
        title.setForeground(CLR_ACCENT);
        bar.add(title, BorderLayout.WEST);

        JPanel centre = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centre.setBackground(CLR_TOOLBAR);

        searchField = new JTextField(22);
        searchField.setFont(FONT_FIELD);
        searchField.setToolTipText("Search by title…");
        searchField.putClientProperty("JTextField.placeholderText", "Search by title…");
        centre.add(searchField);

        JButton btnSearch = toolbarButton("Search", CLR_ACCENT, CLR_TABLE_HDR);
        btnSearch.addActionListener(e -> performSearch());
        centre.add(btnSearch);

        JButton btnRefresh = toolbarButton("↺ Refresh", CLR_BTN_CLEAR, Color.WHITE);
        btnRefresh.addActionListener(e -> { searchField.setText(""); loadTableData(); });
        centre.add(btnRefresh);

        JLabel conditionLabel = new JLabel("  Condition:");
        conditionLabel.setForeground(Color.WHITE);
        conditionLabel.setFont(FONT_LABEL);
        centre.add(conditionLabel);

        conditionFilter = new JComboBox<>(new String[]{
                "All", "Excellent", "Good", "Fair", "Poor", "Under Restoration"
        });
        conditionFilter.setFont(FONT_FIELD);
        conditionFilter.setPreferredSize(new Dimension(160, 28));
        conditionFilter.addActionListener(e -> applyConditionFilter());
        centre.add(conditionFilter);

        bar.add(centre, BorderLayout.CENTER);

        JLabel countHint = new JLabel("Select a row to edit or delete");
        countHint.setFont(FONT_STATUS);
        countHint.setForeground(new Color(148, 163, 184));
        bar.add(countHint, BorderLayout.EAST);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) performSearch();
            }
        });

        return bar;
    }

    private JScrollPane buildTablePane() {
        tableModel = new DefaultTableModel(COL_NAMES, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 6 ? Boolean.class : Object.class;
            }
        };

        table = new JTable(tableModel);
        table.setFont(FONT_TABLE);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(CLR_BORDER);
        table.setSelectionBackground(new Color(212, 175, 55, 60));
        table.setSelectionForeground(CLR_LABEL);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(FONT_TABLE_HDR);
        table.getTableHeader().setBackground(CLR_TABLE_HDR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        for (int i = 0; i < COL_WIDTHS.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(COL_WIDTHS[i]);

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : CLR_TABLE_ALT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        sorter = new TableRowSorter<>(tableModel);

        java.util.Comparator<Object> sayiSiralayici = (o1, o2) -> {
            try {
                java.util.function.Function<Object, Double> toDouble = (obj) -> {
                    if (obj == null) return 0.0;
                    String s = obj.toString().trim();
                    if (s.isEmpty() || s.equals("—")) return 0.0;

                    s = s.replaceAll("[^0-9.,-]", "");

                    int lastComma = s.lastIndexOf(',');
                    int lastDot = s.lastIndexOf('.');

                    if (lastComma > lastDot) {
                        s = s.replace(".", "").replace(",", ".");
                    }

                    else if (lastDot > lastComma) {
                        s = s.replace(",", "");
                    }

                    if (s.isEmpty() || s.equals("-")) return 0.0;
                    return Double.parseDouble(s);
                };

                return Double.compare(toDouble.apply(o1), toDouble.apply(o2));
            } catch (Exception e) { return 0; }
        };
        // -------------------------------------------------------------

        sorter.setComparator(0, sayiSiralayici);
        sorter.setComparator(4, sayiSiralayici);
        sorter.setComparator(7, sayiSiralayici);

        sorter.setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));

        table.setRowSorter(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onRowSelected();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private JPanel buildFormPane() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(CLR_BG);
        outer.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 1, 0, 0, CLR_BORDER),
                new EmptyBorder(0, 0, 0, 0)));
        outer.setMinimumSize(new Dimension(340, 400));
        outer.setPreferredSize(new Dimension(360, 500));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 41, 59));
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel headerLabel = new JLabel("Artifact Details");
        headerLabel.setFont(FONT_SECTION);
        headerLabel.setForeground(CLR_ACCENT);
        header.add(headerLabel, BorderLayout.WEST);
        outer.add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(CLR_BG);
        fields.setBorder(new EmptyBorder(12, 16, 8, 16));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(4, 0, 4, 8);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        int row = 0;

        fTitle       = addFormRow(fields, gc, row++, "Title *",        new JTextField());
        fMedium      = addFormRow(fields, gc, row++, "Medium",         new JTextField());
        fDimensions  = addFormRow(fields, gc, row++, "Dimensions",     new JTextField());
        fCountry     = addFormRow(fields, gc, row++, "Origin Country", new JTextField());
        fYear        = addFormRow(fields, gc, row++, "Creation Year",  new JTextField());
        fAcqDate     = addFormRow(fields, gc, row++, "Acq. Date",      new JTextField());
        fAcqDate.setToolTipText("Format: yyyy-MM-dd");

        addLabel(fields, gc, row, "Condition");
        fCondition = new JComboBox<>(new String[]{
                "Good", "Excellent", "Fair", "Poor", "Under Restoration"
        });
        fCondition.setFont(FONT_FIELD);
        gc.gridx = 1; gc.gridy = row++;
        gc.weightx = 1.0;
        fields.add(fCondition, gc);

        addLabel(fields, gc, row, "On Display?");
        fOnDisplay = new JCheckBox();
        fOnDisplay.setBackground(CLR_BG);
        gc.gridx = 1; gc.gridy = row++;
        fields.add(fOnDisplay, gc);

        fEstValue    = addFormRow(fields, gc, row++, "Est. Value (USD)",new JTextField());
        fArtistId    = addFormRow(fields, gc, row++, "Artist ID",       new JTextField());
        fCollectionId= addFormRow(fields, gc, row++, "Collection ID",   new JTextField());
        fImageUrl    = addFormRow(fields, gc, row++, "Image URL",       new JTextField());

        addLabel(fields, gc, row, "Description");
        fDescription = new JTextArea(3, 18);
        fDescription.setFont(FONT_FIELD);
        fDescription.setLineWrap(true);
        fDescription.setWrapStyleWord(true);
        fDescription.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        JScrollPane descScroll = new JScrollPane(fDescription);
        descScroll.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        gc.gridx = 1; gc.gridy = row;
        gc.weightx = 1.0; gc.weighty = 0.3; gc.fill = GridBagConstraints.BOTH;
        fields.add(descScroll, gc);

        JScrollPane formScrollPane = new JScrollPane(fields);
        formScrollPane.setBorder(BorderFactory.createEmptyBorder());
        formScrollPane.getViewport().setBackground(CLR_BG);
        outer.add(formScrollPane, BorderLayout.CENTER);

        outer.add(buildFormButtons(), BorderLayout.SOUTH);
        return outer;
    }

    private JPanel buildFormButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        panel.setBackground(CLR_BG);
        panel.setBorder(new MatteBorder(1, 0, 0, 0, CLR_BORDER));

        btnAdd    = crudButton("＋ Add New",   CLR_BTN_ADD);
        btnSave   = crudButton("💾 Save",      CLR_BTN_EDIT);
        btnDelete = crudButton("🗑 Delete",    CLR_BTN_DEL);
        btnClear  = crudButton("✕ Clear",      CLR_BTN_CLEAR);

        btnSave.setEnabled(false);
        btnDelete.setEnabled(false);

        btnAdd.addActionListener(e    -> handleAdd());
        btnSave.addActionListener(e   -> handleSave());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e  -> clearForm());

        panel.add(btnAdd);
        panel.add(btnSave);
        panel.add(btnDelete);
        panel.add(btnClear);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(30, 41, 59));
        bar.setBorder(new EmptyBorder(5, 16, 5, 16));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(Color.WHITE);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void loadTableData() {
        setStatus("Loading artifacts…", CLR_STATUS_INF);
        new SwingWorker<List<Artifact>, Void>() {
            protected List<Artifact> doInBackground() { return dao.findAll(); }
            protected void done() {
                try {
                    populateTable(get());
                    setStatus("Loaded " + tableModel.getRowCount() + " artifacts.", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus("Error loading data: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private void populateTable(List<Artifact> list) {
        tableModel.setRowCount(0);
        for (Artifact a : list) {
            tableModel.addRow(new Object[]{
                    a.getArtifactId(),
                    a.getTitle(),
                    a.getMedium(),
                    a.getOriginCountry(),
                    a.getCreationYear(),
                    a.getConditionStatus(),
                    a.isOnDisplay(),
                    a.getEstimatedValue() != null
                            ? String.format("$%,.2f", a.getEstimatedValue()) : "—",
                    a.getArtistName()     != null ? a.getArtistName()     : "—",
                    a.getCollectionName() != null ? a.getCollectionName() : "—"
            });
        }
    }

    private void performSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { loadTableData(); return; }
        setStatus("Searching for: '" + kw + "'…", CLR_STATUS_INF);
        new SwingWorker<List<Artifact>, Void>() {
            protected List<Artifact> doInBackground() { return dao.searchByTitle(kw); }
            protected void done() {
                try {
                    populateTable(get());
                    setStatus("Found " + tableModel.getRowCount() + " result(s).", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus("Search error.", CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private void applyConditionFilter() {
        String selected = (String) conditionFilter.getSelectedItem();
        if ("All".equals(selected)) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)^" + selected + "$", 5));
        }
    }

    private void onRowSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { clearForm(); return; }

        int modelRow = table.convertRowIndexToModel(viewRow);
        selectedArtifactId = (int) tableModel.getValueAt(modelRow, 0);
        isEditMode = true;

        new SwingWorker<Artifact, Void>() {
            protected Artifact doInBackground() { return dao.findById(selectedArtifactId); }
            protected void done() {
                try {
                    Artifact a = get();
                    if (a != null) fillForm(a);
                } catch (Exception ex) {
                    setStatus("Error loading artifact details.", CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private void fillForm(Artifact a) {
        fTitle.setText(a.getTitle());
        fMedium.setText(nvl(a.getMedium()));
        fDimensions.setText(nvl(a.getDimensions()));
        fCountry.setText(nvl(a.getOriginCountry()));
        fYear.setText(a.getCreationYear() != null ? String.valueOf(a.getCreationYear()) : "");
        fAcqDate.setText(a.getAcquisitionDate() != null
                ? a.getAcquisitionDate().format(DATE_FMT) : "");
        fCondition.setSelectedItem(a.getConditionStatus());
        fOnDisplay.setSelected(a.isOnDisplay());
        fEstValue.setText(a.getEstimatedValue() != null
                ? a.getEstimatedValue().toPlainString() : "");
        fArtistId.setText(a.getArtistId() != null ? String.valueOf(a.getArtistId()) : "");
        fCollectionId.setText(a.getCollectionId() != null
                ? String.valueOf(a.getCollectionId()) : "");
        fImageUrl.setText(nvl(a.getImageUrl()));
        fDescription.setText(nvl(a.getDescription()));

        btnSave.setEnabled(true);
        btnDelete.setEnabled(true);
        btnAdd.setEnabled(false);
        setStatus("Editing artifact: '" + a.getTitle() + "'", CLR_STATUS_INF);
    }

    private void handleAdd() {
        String validation = validateForm();
        if (validation != null) { showError(validation); return; }

        Artifact a = collectFormData(new Artifact());
        setStatus("Adding artifact…", CLR_STATUS_INF);
        setFormEnabled(false);

        new SwingWorker<Boolean, Void>() {
            protected Boolean doInBackground() { return dao.insert(a); }
            protected void done() {
                try {
                    if (get()) {
                        setStatus("Artifact '" + a.getTitle() + "' added successfully.", CLR_STATUS_OK);
                        clearForm();
                        loadTableData();
                    } else {
                        setStatus("Insert failed. Check logs.", CLR_STATUS_ERR);
                    }
                } catch (Exception ex) {
                    setStatus("Error: " + ex.getMessage(), CLR_STATUS_ERR);
                } finally { setFormEnabled(true); }
            }
        }.execute();
    }

    private void handleSave() {
        if (selectedArtifactId < 0) { showError("No artifact selected."); return; }
        String validation = validateForm();
        if (validation != null) { showError(validation); return; }

        Artifact a = collectFormData(new Artifact());
        a.setArtifactId(selectedArtifactId);
        setStatus("Saving changes…", CLR_STATUS_INF);
        setFormEnabled(false);

        new SwingWorker<Boolean, Void>() {
            protected Boolean doInBackground() { return dao.update(a); }
            protected void done() {
                try {
                    if (get()) {
                        setStatus("Artifact updated successfully.", CLR_STATUS_OK);
                        loadTableData();
                    } else {
                        setStatus("Update failed. Check logs.", CLR_STATUS_ERR);
                    }
                } catch (Exception ex) {
                    setStatus("Error: " + ex.getMessage(), CLR_STATUS_ERR);
                } finally { setFormEnabled(true); }
            }
        }.execute();
    }

    private void handleDelete() {
        if (selectedArtifactId < 0) return;
        String titleText = fTitle.getText();

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Permanently delete <b>'" + titleText + "'</b>?<br>" +
                        "<small>All linked restoration records will also be removed.</small></html>",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        int idToDelete = selectedArtifactId;
        setStatus("Deleting…", CLR_STATUS_INF);

        new SwingWorker<Boolean, Void>() {
            protected Boolean doInBackground() { return dao.delete(idToDelete); }
            protected void done() {
                try {
                    if (get()) {
                        setStatus("Artifact '" + titleText + "' deleted.", CLR_STATUS_OK);
                        clearForm();
                        loadTableData();
                    } else {
                        setStatus("Delete failed. Check logs.", CLR_STATUS_ERR);
                    }
                } catch (Exception ex) {
                    setStatus("Error: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private Artifact collectFormData(Artifact a) {
        a.setTitle(fTitle.getText().trim());
        a.setMedium(fMedium.getText().trim());
        a.setDimensions(fDimensions.getText().trim());
        a.setOriginCountry(fCountry.getText().trim());
        a.setDescription(fDescription.getText().trim());
        a.setConditionStatus((String) fCondition.getSelectedItem());
        a.setOnDisplay(fOnDisplay.isSelected());
        a.setImageUrl(fImageUrl.getText().trim());

        String yearStr = fYear.getText().trim();
        if (!yearStr.isEmpty()) {
            try { a.setCreationYear(Integer.parseInt(yearStr)); }
            catch (NumberFormatException ignored) {}
        }

        String dateStr = fAcqDate.getText().trim();
        if (!dateStr.isEmpty()) {
            try { a.setAcquisitionDate(LocalDate.parse(dateStr, DATE_FMT)); }
            catch (DateTimeParseException ignored) {}
        }

        String valStr = fEstValue.getText().trim();
        if (!valStr.isEmpty()) {
            try { a.setEstimatedValue(new BigDecimal(valStr)); }
            catch (NumberFormatException ignored) {}
        }

        String artStr = fArtistId.getText().trim();
        if (!artStr.isEmpty()) {
            try { a.setArtistId(Integer.parseInt(artStr)); }
            catch (NumberFormatException ignored) {}
        }

        String colStr = fCollectionId.getText().trim();
        if (!colStr.isEmpty()) {
            try { a.setCollectionId(Integer.parseInt(colStr)); }
            catch (NumberFormatException ignored) {}
        }

        return a;
    }

    private String validateForm() {
        if (fTitle.getText().trim().isEmpty())
            return "Title is required.";
        String yearStr = fYear.getText().trim();
        if (!yearStr.isEmpty()) {
            try { Integer.parseInt(yearStr); }
            catch (NumberFormatException e) { return "Creation Year must be a number."; }
        }
        String dateStr = fAcqDate.getText().trim();
        if (!dateStr.isEmpty()) {
            try { LocalDate.parse(dateStr, DATE_FMT); }
            catch (DateTimeParseException e) { return "Acquisition Date must be yyyy-MM-dd."; }
        }
        String valStr = fEstValue.getText().trim();
        if (!valStr.isEmpty()) {
            try { new BigDecimal(valStr); }
            catch (NumberFormatException e) { return "Estimated Value must be a number."; }
        }
        return null;
    }

    private void clearForm() {
        selectedArtifactId = -1;
        isEditMode = false;
        for (JTextField f : new JTextField[]{
                fTitle, fMedium, fDimensions, fCountry, fYear,
                fAcqDate, fEstValue, fArtistId, fCollectionId, fImageUrl}) {
            f.setText("");
        }
        fDescription.setText("");
        fCondition.setSelectedIndex(0);
        fOnDisplay.setSelected(false);
        btnSave.setEnabled(false);
        btnDelete.setEnabled(false);
        btnAdd.setEnabled(true);
        table.clearSelection();
        setStatus("Ready", Color.WHITE);
    }

    private void setFormEnabled(boolean en) {
        btnAdd.setEnabled(en);
        btnSave.setEnabled(en && isEditMode);
        btnDelete.setEnabled(en && isEditMode);
        btnClear.setEnabled(en);
    }

    @SuppressWarnings("unchecked")
    private <T extends JTextField> T addFormRow(
            JPanel panel, GridBagConstraints gc, int row, String labelText, T field) {
        addLabel(panel, gc, row, labelText);
        field.setFont(FONT_FIELD);
        gc.gridx = 1; gc.gridy = row;
        gc.weightx = 1.0; gc.weighty = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gc);
        return field;
    }

    private void addLabel(JPanel panel, GridBagConstraints gc, int row, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(CLR_LABEL);
        gc.gridx = 0; gc.gridy = row;
        gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        panel.add(lbl, gc);
    }

    private JButton toolbarButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(5, 12, 5, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton crudButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private String nvl(String s) { return s != null ? s : ""; }
}