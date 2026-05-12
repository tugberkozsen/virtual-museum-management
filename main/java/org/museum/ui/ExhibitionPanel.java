package org.museum.ui;

import org.museum.dao.ExhibitionDAO;
import org.museum.model.Exhibition;
import org.museum.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ExhibitionPanel extends JPanel {

    private static final Color CLR_BG          = new Color(248, 247, 243);
    private static final Color CLR_TOOLBAR      = new Color( 15,  23,  42);
    private static final Color CLR_ACCENT       = new Color(212, 175,  55);
    private static final Color CLR_BTN_ADD      = new Color( 22, 163,  74);
    private static final Color CLR_BTN_EDIT     = new Color( 37,  99, 235);
    private static final Color CLR_BTN_DEL      = new Color(220,  38,  38);
    private static final Color CLR_BTN_CLEAR    = new Color(100, 116, 139);
    private static final Color CLR_TABLE_HDR    = new Color( 30,  41,  59);
    private static final Color CLR_TABLE_ALT    = new Color(241, 245, 249);
    private static final Color CLR_LABEL        = new Color( 30,  41,  59);
    private static final Color CLR_BORDER       = new Color(203, 213, 225);
    private static final Color CLR_FIELD_FOCUS  = new Color(212, 175,  55);
    private static final Color CLR_STATUS_OK    = new Color( 22, 163,  74);
    private static final Color CLR_STATUS_ERR   = new Color(220,  38,  38);
    private static final Color CLR_STATUS_INF   = new Color( 37,  99, 235);
    private static final Color CLR_FORM_HDR     = new Color( 30,  41,  59);
    private static final Color CLR_READONLY_BG  = new Color(241, 245, 249);

    private static final Color CLR_BADGE_PLANNED   = new Color( 37,  99, 235);
    private static final Color CLR_BADGE_ONGOING   = new Color( 22, 163,  74);
    private static final Color CLR_BADGE_COMPLETED = new Color(100, 116, 139);
    private static final Color CLR_BADGE_CANCELLED = new Color(220,  38,  38);

    private static final Font FONT_PANEL_TITLE = new Font("Georgia",   Font.BOLD,  18);
    private static final Font FONT_SECTION     = new Font("SansSerif", Font.BOLD,  12);
    private static final Font FONT_LABEL       = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_FIELD       = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_FIELD_RO    = new Font("SansSerif", Font.ITALIC, 12);
    private static final Font FONT_BTN         = new Font("SansSerif", Font.BOLD,  12);
    private static final Font FONT_TABLE       = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HDR   = new Font("SansSerif", Font.BOLD,  13);
    private static final Font FONT_STATUS      = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_DURATION    = new Font("SansSerif", Font.ITALIC, 11);
    private static final Font FONT_BADGE       = new Font("SansSerif", Font.BOLD,  11);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] STATUS_VALUES = {
            "Planned", "Ongoing", "Completed", "Cancelled"
    };

    private static final String[] COL_NAMES = {
            "ID", "Title", "Location", "Start Date", "End Date",
            "Price ($)", "Capacity", "Status", "Organiser"
    };
    private static final int[] COL_WIDTHS = {
            45, 220, 160, 95, 95, 80, 75, 110, 160
    };

    private final ExhibitionDAO dao         = new ExhibitionDAO();
    private int                 selectedId  = -1;
    private boolean             isEditMode  = false;

    private DefaultTableModel                tableModel;
    private JTable                           table;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField         searchField;
    private JComboBox<String>  statusFilter;
    private JLabel             statusLabel;

    private JTextField         fTitle;
    private JTextField         fLocation;
    private JTextField         fStartDate;
    private JTextField         fEndDate;
    private JLabel             fDuration;
    private JTextField         fTicketPrice;
    private JTextField         fMaxCapacity;
    private JTextField         fOrganizerId;
    private JTextField         fOrganizerName;
    private JComboBox<String>  fStatus;
    private JTextArea          fDescription;

    private JButton btnAdd, btnSave, btnDelete, btnClear;

    public ExhibitionPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(CLR_BG);

        add(buildToolbar(),   BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildTablePane(),
                buildFormPane());
        split.setDividerLocation(640);
        split.setDividerSize(6);
        split.setResizeWeight(0.65);
        split.setBackground(CLR_BG);
        add(split, BorderLayout.CENTER);

        add(buildStatusBar(), BorderLayout.SOUTH);

        loadAllExhibitions();
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(CLR_TOOLBAR);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("🎭  Exhibition Management");
        title.setFont(FONT_PANEL_TITLE);
        title.setForeground(CLR_ACCENT);
        bar.add(title, BorderLayout.WEST);

        JPanel centre = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centre.setBackground(CLR_TOOLBAR);

        searchField = new JTextField(22);
        searchField.setFont(FONT_FIELD);
        searchField.putClientProperty("JTextField.placeholderText", "Search by title…");
        searchField.setToolTipText("Type a title keyword and press Enter or Search");
        centre.add(searchField);

        JButton btnSearch = toolbarButton("Search", CLR_ACCENT, CLR_TABLE_HDR);
        btnSearch.addActionListener(e -> performSearch());
        centre.add(btnSearch);

        JButton btnRefresh = toolbarButton("↺ Refresh", CLR_BTN_CLEAR, Color.WHITE);
        btnRefresh.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            loadAllExhibitions();
        });
        centre.add(btnRefresh);

        JLabel filterLabel = new JLabel("  Status:");
        filterLabel.setForeground(Color.WHITE);
        filterLabel.setFont(FONT_LABEL);
        centre.add(filterLabel);

        statusFilter = new JComboBox<>(new String[]{
                "All", "Planned", "Ongoing", "Completed", "Cancelled"
        });
        statusFilter.setFont(FONT_FIELD);
        statusFilter.setPreferredSize(new Dimension(130, 28));
        statusFilter.addActionListener(e -> applyStatusFilter());
        centre.add(statusFilter);

        bar.add(centre, BorderLayout.CENTER);

        JLabel hint = new JLabel("Select a row to edit or delete  ");
        hint.setFont(FONT_STATUS);
        hint.setForeground(new Color(148, 163, 184));
        bar.add(hint, BorderLayout.EAST);

        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) performSearch();
            }
        });

        return bar;
    }

    private JScrollPane buildTablePane() {
        tableModel = new DefaultTableModel(COL_NAMES, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(FONT_TABLE);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(CLR_BORDER);
        table.setSelectionBackground(new Color(212, 175, 55, 60));
        table.setSelectionForeground(CLR_LABEL);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(FONT_TABLE_HDR);
        table.getTableHeader().setBackground(CLR_TABLE_HDR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        for (int i = 0; i < COL_WIDTHS.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(COL_WIDTHS[i]);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : CLR_TABLE_ALT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });

        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());

        sorter = new TableRowSorter<>(tableModel);

        java.util.Comparator<Object> sayiSiralayici = (o1, o2) -> {
            try {
                String s1 = o1 == null ? "0" : o1.toString().replaceAll("[^0-9.,-]", "");
                String s2 = o2 == null ? "0" : o2.toString().replaceAll("[^0-9.,-]", "");

                if (s1.contains(",") && s1.contains(".")) s1 = s1.replace(",", "");
                if (s2.contains(",") && s2.contains(".")) s2 = s2.replace(",", "");
                s1 = s1.replace(",", ".");
                s2 = s2.replace(",", ".");

                return Double.compare(s1.isEmpty() ? 0 : Double.parseDouble(s1),
                        s2.isEmpty() ? 0 : Double.parseDouble(s2));
            } catch (Exception e) { return 0; }
        };

        sorter.setComparator(0, sayiSiralayici); // ID (0. Sütun)
        sorter.setComparator(5, sayiSiralayici); // Price (5. Sütun)
        sorter.setComparator(6, sayiSiralayici); // Capacity (6. Sütun)

        sorter.setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
        // --------------------------------------------------------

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
        outer.setBorder(new MatteBorder(0, 1, 0, 0, CLR_BORDER));
        outer.setMinimumSize(new Dimension(340, 400));
        outer.setPreferredSize(new Dimension(360, 600));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CLR_FORM_HDR);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel headerLabel = new JLabel("Exhibition Details");
        headerLabel.setFont(FONT_SECTION);
        headerLabel.setForeground(CLR_ACCENT);
        header.add(headerLabel, BorderLayout.WEST);
        outer.add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(CLR_BG);
        fields.setBorder(new EmptyBorder(12, 16, 8, 16));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(5, 0, 5, 8);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        int row = 0;

        fTitle = addFormRow(fields, gc, row++, "Title *", new JTextField());

        fLocation = addFormRow(fields, gc, row++, "Location", new JTextField());

        addSectionDivider(fields, gc, row++, "Schedule  (yyyy-MM-dd)");

        fStartDate = addFormRow(fields, gc, row++, "Start Date *", new JTextField());
        fStartDate.setToolTipText("Format: yyyy-MM-dd  e.g. 2026-09-01");

        fEndDate = addFormRow(fields, gc, row++, "End Date *", new JTextField());
        fEndDate.setToolTipText("Format: yyyy-MM-dd  must be >= start date");

        addLabel(fields, gc, row, "Duration");
        fDuration = new JLabel("—");
        fDuration.setFont(FONT_DURATION);
        fDuration.setForeground(new Color(100, 116, 139));
        gc.gridx = 1; gc.gridy = row++;
        gc.weightx = 1.0;
        fields.add(fDuration, gc);

        FocusAdapter dateListener = new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { updateDurationLabel(); }
        };
        fStartDate.addFocusListener(dateListener);
        fEndDate.addFocusListener(dateListener);

        addSectionDivider(fields, gc, row++, "Pricing & Capacity");

        fTicketPrice = addFormRow(fields, gc, row++, "Ticket Price ($) *", new JTextField());
        fTicketPrice.setToolTipText("e.g. 12.50   Enter 0 for free admission");

        fMaxCapacity = addFormRow(fields, gc, row++, "Max Capacity", new JTextField());
        fMaxCapacity.setToolTipText("Leave blank for unlimited capacity");

        addSectionDivider(fields, gc, row++, "Administration");

        addLabel(fields, gc, row, "Status *");
        fStatus = new JComboBox<>(STATUS_VALUES);
        fStatus.setFont(FONT_FIELD);
        fStatus.setRenderer(new StatusComboRenderer());
        gc.gridx = 1; gc.gridy = row++;
        gc.weightx = 1.0;
        fields.add(fStatus, gc);

        fOrganizerId = addFormRow(fields, gc, row++, "Organizer ID", new JTextField());
        fOrganizerId.setToolTipText("Enter the User ID of the curator organising this exhibition");

        addLabel(fields, gc, row, "Organizer Name");
        fOrganizerName = new JTextField("—");
        fOrganizerName.setFont(FONT_FIELD_RO);
        fOrganizerName.setEditable(false);
        fOrganizerName.setBackground(CLR_READONLY_BG);
        fOrganizerName.setForeground(new Color(100, 116, 139));
        fOrganizerName.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_BORDER),
                new EmptyBorder(3, 8, 3, 8)));
        gc.gridx = 1; gc.gridy = row++;
        gc.weightx = 1.0;
        fields.add(fOrganizerName, gc);

        addSectionDivider(fields, gc, row++, "Description");

        addLabel(fields, gc, row, "Notes");
        fDescription = new JTextArea(4, 18);
        fDescription.setFont(FONT_FIELD);
        fDescription.setLineWrap(true);
        fDescription.setWrapStyleWord(true);
        fDescription.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_BORDER),
                new EmptyBorder(4, 6, 4, 6)));
        JScrollPane descScroll = new JScrollPane(fDescription);
        descScroll.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        gc.gridx  = 1; gc.gridy = row;
        gc.weightx = 1.0; gc.weighty = 1.0;
        gc.fill = GridBagConstraints.BOTH;
        fields.add(descScroll, gc);

        JScrollPane formScroll = new JScrollPane(fields);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(CLR_BG);
        outer.add(formScroll, BorderLayout.CENTER);

        outer.add(buildFormButtons(), BorderLayout.SOUTH);
        return outer;
    }

    private JPanel buildFormButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        panel.setBackground(CLR_BG);
        panel.setBorder(new MatteBorder(1, 0, 0, 0, CLR_BORDER));

        btnAdd    = crudButton("＋ Add New",  CLR_BTN_ADD);
        btnSave   = crudButton("💾 Save",     CLR_BTN_EDIT);
        btnDelete = crudButton("🗑 Delete",   CLR_BTN_DEL);
        btnClear  = crudButton("✕ Clear",     CLR_BTN_CLEAR);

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
        bar.setBackground(CLR_FORM_HDR);
        bar.setBorder(new EmptyBorder(5, 16, 5, 16));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(Color.WHITE);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void loadAllExhibitions() {
        setStatus("Loading exhibitions…", CLR_STATUS_INF);
        new SwingWorker<List<Exhibition>, Void>() {
            @Override protected List<Exhibition> doInBackground() { return dao.findAll(); }
            @Override protected void done() {
                try {
                    populateTable(get());
                    setStatus("Loaded " + tableModel.getRowCount() + " exhibition(s).", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus("Error loading data: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private void populateTable(List<Exhibition> list) {
        tableModel.setRowCount(0);
        for (Exhibition ex : list) {
            tableModel.addRow(new Object[]{
                    ex.getExhibitionId(),
                    ex.getTitle(),
                    nvl(ex.getLocation()),
                    ex.getStartDate()   != null ? ex.getStartDate().format(DATE_FMT)   : "—",
                    ex.getEndDate()     != null ? ex.getEndDate().format(DATE_FMT)     : "—",
                    ex.getTicketPrice() != null
                            ? String.format("%.2f", ex.getTicketPrice()) : "0.00",
                    ex.getMaxCapacity() != null
                            ? ex.getMaxCapacity().toString() : "Unlimited",
                    ex.getStatus(),
                    ex.getOrganizerName() != null ? ex.getOrganizerName() : "—"
            });
        }
    }

    private void performSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) {
            sorter.setRowFilter(null);
            setStatus("Showing all exhibitions.", CLR_STATUS_OK);
            return;
        }
        try {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + kw, 1));
            int visible = table.getRowCount();
            setStatus("Found " + visible + " result(s) for '" + kw + "'.", CLR_STATUS_OK);
        } catch (java.util.regex.PatternSyntaxException ex) {
            setStatus("Invalid search pattern.", CLR_STATUS_ERR);
        }
    }

    private void applyStatusFilter() {
        String selected = (String) statusFilter.getSelectedItem();
        if ("All".equals(selected)) {
            loadAllExhibitions();
            return;
        }
        setStatus("Filtering by status: " + selected + "…", CLR_STATUS_INF);
        new SwingWorker<List<Exhibition>, Void>() {
            @Override protected List<Exhibition> doInBackground() {
                return dao.findByStatus(selected);
            }
            @Override protected void done() {
                try {
                    populateTable(get());
                    setStatus("Showing " + tableModel.getRowCount()
                            + " '" + selected + "' exhibition(s).", CLR_STATUS_OK);
                } catch (Exception ex) {
                    setStatus("Filter error: " + ex.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private void onRowSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { clearForm(); return; }

        int modelRow = table.convertRowIndexToModel(viewRow);
        selectedId   = (int) tableModel.getValueAt(modelRow, 0);
        isEditMode   = true;

        new SwingWorker<Exhibition, Void>() {
            @Override protected Exhibition doInBackground() {
                return dao.findById(selectedId);
            }
            @Override protected void done() {
                try {
                    Exhibition ex = get();
                    if (ex != null) fillForm(ex);
                } catch (Exception ex) {
                    setStatus("Error loading exhibition details.", CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private void fillForm(Exhibition ex) {
        fTitle.setText(ex.getTitle());
        fLocation.setText(nvl(ex.getLocation()));
        fStartDate.setText(ex.getStartDate() != null
                ? ex.getStartDate().format(DATE_FMT) : "");
        fEndDate.setText(ex.getEndDate() != null
                ? ex.getEndDate().format(DATE_FMT) : "");
        fTicketPrice.setText(ex.getTicketPrice() != null
                ? ex.getTicketPrice().toPlainString() : "0.00");
        fMaxCapacity.setText(ex.getMaxCapacity() != null
                ? ex.getMaxCapacity().toString() : "");
        fStatus.setSelectedItem(ex.getStatus() != null ? ex.getStatus() : "Planned");
        fOrganizerId.setText(ex.getOrganizerId() != null
                ? ex.getOrganizerId().toString() : "");
        fOrganizerName.setText(ex.getOrganizerName() != null
                ? ex.getOrganizerName() : "—");
        fDescription.setText(nvl(ex.getDescription()));

        updateDurationLabel();

        btnSave.setEnabled(true);
        btnDelete.setEnabled(true);
        btnAdd.setEnabled(false);
        setStatus("Editing: '" + ex.getTitle() + "'", CLR_STATUS_INF);
    }

    private void handleAdd() {
        String error = validateForm();
        if (error != null) { showError(error); return; }

        Exhibition ex = collectFormData(new Exhibition());
        setStatus("Adding exhibition…", CLR_STATUS_INF);
        setFormEnabled(false);

        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return dao.insert(ex); }
            @Override protected void done() {
                try {
                    if (get()) {
                        setStatus("Exhibition '" + ex.getTitle() + "' added (ID " + ex.getExhibitionId() + ").", CLR_STATUS_OK);
                        clearForm();
                        loadAllExhibitions();
                    } else {
                        setStatus("Insert failed — check logs.", CLR_STATUS_ERR);
                    }
                } catch (Exception exc) {
                    setStatus("Error: " + exc.getMessage(), CLR_STATUS_ERR);
                } finally { setFormEnabled(true); }
            }
        }.execute();
    }

    private void handleSave() {
        if (selectedId < 0) { showError("No exhibition selected."); return; }
        String error = validateForm();
        if (error != null) { showError(error); return; }

        Exhibition ex = collectFormData(new Exhibition());
        ex.setExhibitionId(selectedId);
        setStatus("Saving changes…", CLR_STATUS_INF);
        setFormEnabled(false);

        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return dao.update(ex); }
            @Override protected void done() {
                try {
                    if (get()) {
                        setStatus("Exhibition updated successfully.", CLR_STATUS_OK);
                        loadAllExhibitions();
                    } else {
                        setStatus("Update failed — check logs.", CLR_STATUS_ERR);
                    }
                } catch (Exception exc) {
                    setStatus("Error: " + exc.getMessage(), CLR_STATUS_ERR);
                } finally { setFormEnabled(true); }
            }
        }.execute();
    }

    private void handleDelete() {
        if (selectedId < 0) return;
        String titleText = fTitle.getText().trim();

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Permanently delete <b>'" + titleText + "'</b>?<br>"
                        + "<small>All linked tickets and exhibition–artifact assignments<br>"
                        + "will also be removed (ON DELETE CASCADE).</small></html>",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        int idToDelete = selectedId;
        setStatus("Deleting…", CLR_STATUS_INF);

        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return dao.delete(idToDelete); }
            @Override protected void done() {
                try {
                    if (get()) {
                        setStatus("Exhibition '" + titleText + "' deleted.", CLR_STATUS_OK);
                        clearForm();
                        loadAllExhibitions();
                    } else {
                        setStatus("Delete failed — check logs.", CLR_STATUS_ERR);
                    }
                } catch (Exception exc) {
                    setStatus("Error: " + exc.getMessage(), CLR_STATUS_ERR);
                }
            }
        }.execute();
    }

    private Exhibition collectFormData(Exhibition ex) {
        ex.setTitle(fTitle.getText().trim());
        ex.setLocation(fLocation.getText().trim());
        ex.setDescription(fDescription.getText().trim());
        ex.setStatus((String) fStatus.getSelectedItem());

        ex.setStartDate(parseDateSilent(fStartDate.getText().trim()));
        ex.setEndDate(parseDateSilent(fEndDate.getText().trim()));

        String priceStr = fTicketPrice.getText().trim();
        try {
            ex.setTicketPrice(new BigDecimal(priceStr.isEmpty() ? "0" : priceStr));
        } catch (NumberFormatException ignored) {
            ex.setTicketPrice(BigDecimal.ZERO);
        }

        String capStr = fMaxCapacity.getText().trim();
        if (!capStr.isEmpty()) {
            try { ex.setMaxCapacity(Integer.parseInt(capStr)); }
            catch (NumberFormatException ignored) { ex.setMaxCapacity(null); }
        } else {
            ex.setMaxCapacity(null);
        }

        String orgStr = fOrganizerId.getText().trim();
        if (!orgStr.isEmpty()) {
            try { ex.setOrganizerId(Integer.parseInt(orgStr)); }
            catch (NumberFormatException ignored) { ex.setOrganizerId(null); }
        } else {
            ex.setOrganizerId(null);
        }

        return ex;
    }

    private String validateForm() {

        if (fTitle.getText().trim().isEmpty())
            return "Title is required.";

        LocalDate startDate = parseDateSilent(fStartDate.getText().trim());
        if (startDate == null)
            return "Start Date is required and must be in yyyy-MM-dd format.";

        LocalDate endDate = parseDateSilent(fEndDate.getText().trim());
        if (endDate == null)
            return "End Date is required and must be in yyyy-MM-dd format.";

        if (endDate.isBefore(startDate))
            return "End Date cannot be before Start Date.";

        String priceStr = fTicketPrice.getText().trim();
        if (!priceStr.isEmpty()) {
            try {
                BigDecimal price = new BigDecimal(priceStr);
                if (price.compareTo(BigDecimal.ZERO) < 0)
                    return "Ticket Price cannot be negative.";
            } catch (NumberFormatException e) {
                return "Ticket Price must be a valid number (e.g. 12.50).";
            }
        } else {
            return "Ticket Price is required. Enter 0 for free admission.";
        }

        String capStr = fMaxCapacity.getText().trim();
        if (!capStr.isEmpty()) {
            try {
                int cap = Integer.parseInt(capStr);
                if (cap < 1) return "Max Capacity must be a positive whole number.";
            } catch (NumberFormatException e) {
                return "Max Capacity must be a whole number (e.g. 150).";
            }
        }

        String orgStr = fOrganizerId.getText().trim();
        if (!orgStr.isEmpty()) {
            try {
                int orgId = Integer.parseInt(orgStr);
                if (orgId < 1) return "Organizer ID must be a positive integer.";
            } catch (NumberFormatException e) {
                return "Organizer ID must be a whole number matching a User ID.";
            }
        }

        return null;    // all checks passed
    }

    private void clearForm() {
        selectedId = -1;
        isEditMode = false;
        fTitle.setText("");
        fLocation.setText("");
        fStartDate.setText("");
        fEndDate.setText("");
        fTicketPrice.setText("");
        fMaxCapacity.setText("");
        fOrganizerId.setText("");
        fOrganizerName.setText("—");
        fDuration.setText("—");
        fStatus.setSelectedIndex(0);
        fDescription.setText("");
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
        fTitle.setEnabled(en);
        fLocation.setEnabled(en);
        fStartDate.setEnabled(en);
        fEndDate.setEnabled(en);
        fTicketPrice.setEnabled(en);
        fMaxCapacity.setEnabled(en);
        fOrganizerId.setEnabled(en);
        fStatus.setEnabled(en);
        fDescription.setEnabled(en);
    }

    private void updateDurationLabel() {
        LocalDate start = parseDateSilent(fStartDate.getText().trim());
        LocalDate end   = parseDateSilent(fEndDate.getText().trim());
        if (start != null && end != null && !end.isBefore(start)) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(start, end);
            fDuration.setText(days + " day" + (days == 1 ? "" : "s"));
            fDuration.setForeground(CLR_STATUS_OK);
        } else if (start != null && end != null && end.isBefore(start)) {
            fDuration.setText("⚠ End before Start");
            fDuration.setForeground(CLR_STATUS_ERR);
        } else {
            fDuration.setText("—");
            fDuration.setForeground(new Color(100, 116, 139));
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {

            JLabel label = new JLabel(value != null ? value.toString() : "");
            label.setFont(FONT_BADGE);
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setBorder(new EmptyBorder(4, 10, 4, 10));

            if (!isSelected) {
                String status = value != null ? value.toString() : "";
                Color bg = switch (status) {
                    case "Planned"   -> CLR_BADGE_PLANNED;
                    case "Ongoing"   -> CLR_BADGE_ONGOING;
                    case "Completed" -> CLR_BADGE_COMPLETED;
                    case "Cancelled" -> CLR_BADGE_CANCELLED;
                    default          -> new Color(100, 116, 139);
                };
                label.setBackground(bg);
                label.setForeground(Color.WHITE);
            } else {
                label.setBackground(new Color(212, 175, 55, 60));
                label.setForeground(CLR_LABEL);
            }
            return label;
        }
    }

    private static class StatusComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {

            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(4, 10, 4, 10));

            if (!isSelected && value != null) {
                Color fg = switch (value.toString()) {
                    case "Planned"   -> CLR_BADGE_PLANNED;
                    case "Ongoing"   -> CLR_BADGE_ONGOING;
                    case "Completed" -> CLR_BADGE_COMPLETED;
                    case "Cancelled" -> CLR_BADGE_CANCELLED;
                    default          -> CLR_LABEL;
                };
                label.setForeground(fg);
                label.setFont(new Font("SansSerif", Font.BOLD, 13));
            }
            return label;
        }
    }

    private <T extends JTextField> T addFormRow(
            JPanel panel, GridBagConstraints gc, int row, String labelText, T field) {
        addLabel(panel, gc, row, labelText);
        field.setFont(FONT_FIELD);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_BORDER),
                new EmptyBorder(4, 8, 4, 8)));

        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CLR_FIELD_FOCUS, 2),
                        new EmptyBorder(3, 7, 3, 7)));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CLR_BORDER),
                        new EmptyBorder(4, 8, 4, 8)));
            }
        });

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

    private void addSectionDivider(JPanel panel, GridBagConstraints gc,
                                   int row, String text) {
        JLabel divider = new JLabel(text.toUpperCase());
        divider.setFont(new Font("SansSerif", Font.BOLD, 10));
        divider.setForeground(new Color(148, 163, 184));
        divider.setBorder(new MatteBorder(0, 0, 1, 0, CLR_BORDER));

        GridBagConstraints divGc = new GridBagConstraints();
        divGc.gridx     = 0;
        divGc.gridy     = row;
        divGc.gridwidth = 2;
        divGc.fill      = GridBagConstraints.HORIZONTAL;
        divGc.insets    = new Insets(10, 0, 4, 0);
        divGc.anchor    = GridBagConstraints.WEST;
        panel.add(divider, divGc);
    }

    private JButton toolbarButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(5, 12, 5, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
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

    private LocalDate parseDateSilent(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s, DATE_FMT); }
        catch (DateTimeParseException e) { return null; }
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private String nvl(String s) { return s != null ? s : ""; }
}