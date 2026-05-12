package org.museum.ui;

import org.museum.dao.AuthDAO;
import org.museum.model.User;

import org.museum.ui.admin.ReportingDashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private static final Color CLR_BRAND_BG      = new Color(15,  23,  42);
    private static final Color CLR_BRAND_ACCENT   = new Color(212, 175,  55);
    private static final Color CLR_BRAND_SUBTITLE = new Color(148, 163, 184);
    private static final Color CLR_FORM_BG        = new Color(248, 247, 243);
    private static final Color CLR_FIELD_BG       = Color.WHITE;
    private static final Color CLR_FIELD_BORDER   = new Color(203, 213, 225);
    private static final Color CLR_FIELD_FOCUS    = new Color(212, 175,  55);
    private static final Color CLR_LABEL          = new Color( 30,  41,  59);
    private static final Color CLR_HINT           = new Color(148, 163, 184);
    private static final Color CLR_BTN_BG         = new Color(212, 175,  55);
    private static final Color CLR_BTN_HOVER      = new Color(180, 145,  30);
    private static final Color CLR_BTN_TEXT       = new Color( 15,  23,  42);
    private static final Color CLR_ERROR          = new Color(220,  38,  38);
    private static final Color CLR_SUCCESS        = new Color( 22, 163,  74);

    private static final Font FONT_BRAND_TITLE   = new Font("Georgia",    Font.BOLD,  32);
    private static final Font FONT_BRAND_SUB     = new Font("Georgia",    Font.ITALIC,13);
    private static final Font FONT_FORM_HEADING  = new Font("Georgia",    Font.BOLD,  22);
    private static final Font FONT_LABEL         = new Font("SansSerif",  Font.BOLD,  12);
    private static final Font FONT_FIELD         = new Font("SansSerif",  Font.PLAIN, 14);
    private static final Font FONT_BUTTON        = new Font("SansSerif",  Font.BOLD,  14);
    private static final Font FONT_HINT          = new Font("SansSerif",  Font.PLAIN, 11);
    private static final Font FONT_STATUS        = new Font("SansSerif",  Font.PLAIN, 12);

    private static final int FRAME_W  = 820;
    private static final int FRAME_H  = 520;
    private static final int BRAND_W  = 300;

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;
    private JLabel         statusLabel;
    private JCheckBox      showPasswordBox;

    private final AuthDAO authDAO = new AuthDAO();

    public LoginFrame() {
        setTitle("Virtual Museum — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(FRAME_W, FRAME_H);
        setResizable(false);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, FRAME_W, FRAME_H, 20, 20));

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(),  BorderLayout.CENTER);
        setContentPane(root);

        enableWindowDrag(root);
    }

    private JPanel buildBrandPanel() {

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setColor(CLR_BRAND_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(212, 175, 55, 40));
                g2.setStroke(new BasicStroke(80f));
                g2.drawLine(-40, getHeight(), getWidth() + 40, 0);

                g2.setColor(CLR_BRAND_ACCENT);
                g2.fillRect(0, 0, getWidth(), 4);

                g2.dispose();
            }
        };

        panel.setPreferredSize(new Dimension(BRAND_W, FRAME_H));
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.insets = new Insets(6, 20, 6, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel iconLabel = new JLabel("\uD83C\uDFDB", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        iconLabel.setForeground(CLR_BRAND_ACCENT);
        panel.add(iconLabel, gbc);

        JLabel title = new JLabel("MUSEUM", SwingConstants.CENTER);
        title.setFont(FONT_BRAND_TITLE);
        title.setForeground(CLR_BRAND_ACCENT);
        panel.add(title, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(212, 175, 55, 90));
        sep.setPreferredSize(new Dimension(160, 1));
        panel.add(sep, gbc);

        JLabel sub = new JLabel("<html><div style='text-align:center;'>"
                + "Collection &amp;<br>Vault Management</div></html>",
                SwingConstants.CENTER);
        sub.setFont(FONT_BRAND_SUB);
        sub.setForeground(CLR_BRAND_SUBTITLE);
        panel.add(sub, gbc);

        JLabel version = new JLabel("v1.0  ·  ADMS Project", SwingConstants.CENTER);
        version.setFont(new Font("SansSerif", Font.PLAIN, 10));
        version.setForeground(new Color(71, 85, 105));

        GridBagConstraints gbcBottom = new GridBagConstraints();
        gbcBottom.gridx = 0;
        gbcBottom.gridy = 10;
        gbcBottom.anchor = GridBagConstraints.SOUTH;
        gbcBottom.insets = new Insets(0, 0, 18, 0);
        gbcBottom.weighty = 1.0;
        panel.add(version, gbcBottom);

        return panel;
    }

    private JPanel buildFormPanel() {

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(CLR_FORM_BG);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(CLR_FORM_BG);
        form.setBorder(new EmptyBorder(0, 48, 0, 48));
        form.setMaximumSize(new Dimension(440, Integer.MAX_VALUE));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        topBar.setBackground(CLR_FORM_BG);
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        closeBtn.setForeground(CLR_HINT);
        closeBtn.setBorderPainted(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(CLR_ERROR); }
            public void mouseExited(MouseEvent e)  { closeBtn.setForeground(CLR_HINT);  }
        });
        topBar.add(closeBtn);

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(FONT_FORM_HEADING);
        heading.setForeground(CLR_LABEL);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subHeading = new JLabel("Sign in to your account to continue");
        subHeading.setFont(FONT_HINT);
        subHeading.setForeground(CLR_HINT);
        subHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = makeLabel("USERNAME");
        usernameField = new JTextField(20);
        styleTextField(usernameField);
        setPlaceholder(usernameField, "e.g. curator_sophia");

        JLabel passLabel = makeLabel("PASSWORD");
        passwordField = new JPasswordField(20);
        styleTextField(passwordField);
        setPasswordPlaceholder(passwordField);

        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setFont(FONT_HINT);
        showPasswordBox.setForeground(CLR_HINT);
        showPasswordBox.setBackground(CLR_FORM_BG);
        showPasswordBox.setFocusPainted(false);
        showPasswordBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordBox.addActionListener(e -> togglePasswordVisibility());

        statusLabel = new JLabel(" ");
        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(CLR_ERROR);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginButton = buildLoginButton();

        JLabel hintLabel = new JLabel("Use your museum system credentials");
        hintLabel.setFont(FONT_HINT);
        hintLabel.setForeground(CLR_HINT);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(gap(10));
        form.add(heading);
        form.add(gap(4));
        form.add(subHeading);
        form.add(gap(28));
        form.add(userLabel);
        form.add(gap(6));
        form.add(usernameField);
        form.add(gap(18));
        form.add(passLabel);
        form.add(gap(6));
        form.add(passwordField);
        form.add(gap(8));
        form.add(showPasswordBox);
        form.add(gap(6));
        form.add(statusLabel);
        form.add(gap(18));
        form.add(loginButton);
        form.add(gap(14));
        form.add(hintLabel);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(CLR_FORM_BG);
        right.add(topBar, BorderLayout.NORTH);
        right.add(outer,  BorderLayout.CENTER);

        outer.add(form);
        return right;
    }

    private JButton buildLoginButton() {
        JButton btn = new JButton("Sign In") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed()  ? CLR_BTN_HOVER
                        : getModel().isRollover() ? CLR_BTN_HOVER
                          : CLR_BTN_BG;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(CLR_BTN_TEXT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(280, 44));

        btn.addActionListener(e -> performLogin());

        KeyAdapter enterKey = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) performLogin();
            }
        };
        usernameField.addKeyListener(enterKey);
        passwordField.addKeyListener(enterKey);

        return btn;
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0');  // wipe raw char[] immediately

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Please enter both username and password.", CLR_ERROR);
            shakeWindow();
            return;
        }

        setFormEnabled(false);
        showStatus("Authenticating…", CLR_HINT);

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return authDAO.authenticate(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        onLoginSuccess(user);
                    } else {
                        onLoginFailure();
                    }
                } catch (Exception ex) {
                    showStatus("Connection error. Please try again.", CLR_ERROR);
                    setFormEnabled(true);
                }
            }
        }.execute();
    }

    private void onLoginSuccess(User user) {
        showStatus("✓  Welcome, " + user.getFullName() + "!", CLR_SUCCESS);

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       AUTHENTICATION SUCCESSFUL      ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf( "║  User ID  : %-25d║%n", user.getUserId());
        System.out.printf( "║  Username : %-25s║%n", user.getUsername());
        System.out.printf( "║  Name     : %-25s║%n", user.getFullName());
        System.out.printf( "║  Email    : %-25s║%n", user.getEmail());
        System.out.printf( "║  Role     : %-25s║%n", user.getRole());
        System.out.println("╚══════════════════════════════════════╝");

        Timer timer = new Timer(900, e -> {
            dispose();
            routeToDashboard(user);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void onLoginFailure() {
        showStatus("Invalid username or password. Please try again.", CLR_ERROR);
        passwordField.setText("");
        setFormEnabled(true);
        shakeWindow();
    }

    private void routeToDashboard(User user) {

        switch (user.getRole()) {

            case "Admin" -> {
                System.out.println("[ROUTER] Opening Admin Dashboard for: " + user.getUsername());

                JFrame adminFrame = new JFrame("Museum Management System - Admin Dashboard | Welcome, " + user.getFullName());
                adminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                adminFrame.setSize(1100, 750);
                adminFrame.setLocationRelativeTo(null);

                adminFrame.add(new ReportingDashboard(user));
                adminFrame.setVisible(true);
            }

            case "Curator" -> {
                System.out.println("[ROUTER] Opening Curator Dashboard for: " + user.getUsername());

                CuratorDashboardFrame dashboard = new CuratorDashboardFrame(user);
                dashboard.setVisible(true);
            }

            case "Visitor" -> {
                System.out.println("[ROUTER] Opening Visitor Portal for: " + user.getUsername());
                showRolePlaceholder(user,
                        "Visitor Portal",
                        "Access: Browse Collections · Book Tickets · View Exhibitions",
                        new Color(69, 26, 3));
                // TODO: new VisitorPortalFrame(user).setVisible(true);
            }

            default -> {
                System.err.println("[ROUTER] Unknown role: " + user.getRole());
                JOptionPane.showMessageDialog(null,
                        "Unrecognised role: " + user.getRole(),
                        "Routing Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showRolePlaceholder(User user, String title, String access, Color accent) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel roleTag = new JLabel("  " + user.getRole().toUpperCase() + "  ",
                SwingConstants.CENTER);
        roleTag.setFont(new Font("SansSerif", Font.BOLD, 11));
        roleTag.setForeground(Color.WHITE);
        roleTag.setOpaque(true);
        roleTag.setBackground(accent);
        roleTag.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel nameLabel = new JLabel("Logged in as: " + user.getFullName());
        nameLabel.setFont(new Font("Georgia", Font.BOLD, 16));

        JLabel accessLabel = new JLabel("<html><b>Module Access:</b><br>" + access + "</html>");
        accessLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        panel.add(roleTag,    BorderLayout.NORTH);
        panel.add(nameLabel,  BorderLayout.CENTER);
        panel.add(accessLabel,BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(null, panel, title, JOptionPane.PLAIN_MESSAGE);
        System.exit(0);
    }

    private void styleTextField(JTextField field) {
        field.setFont(FONT_FIELD);
        field.setBackground(CLR_FIELD_BG);
        field.setForeground(CLR_LABEL);
        field.setCaretColor(CLR_LABEL);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(280, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(CLR_FIELD_BORDER, 8),
                new EmptyBorder(4, 12, 4, 12)));

        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(CLR_FIELD_FOCUS, 8),
                        new EmptyBorder(4, 12, 4, 12)));
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(CLR_FIELD_BORDER, 8),
                        new EmptyBorder(4, 12, 4, 12)));
            }
        });
    }

    private void setPlaceholder(JTextField field, String text) {
        field.setForeground(CLR_HINT);
        field.setText(text);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(text)) {
                    field.setText("");
                    field.setForeground(CLR_LABEL);
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setForeground(CLR_HINT);
                    field.setText(text);
                }
            }
        });
    }

    private void setPasswordPlaceholder(JPasswordField field) {
        field.setForeground(CLR_HINT);
        field.setEchoChar((char) 0);
        field.setText("Enter your password");
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (String.valueOf(field.getPassword()).equals("Enter your password")) {
                    field.setText("");
                    field.setForeground(CLR_LABEL);
                    field.setEchoChar('●');
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setForeground(CLR_HINT);
                    field.setEchoChar((char) 0);
                    field.setText("Enter your password");
                }
            }
        });
    }

    private void togglePasswordVisibility() {
        boolean show = showPasswordBox.isSelected();
        passwordField.setEchoChar(show ? (char) 0 : '●');
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(CLR_LABEL);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private Component gap(int height) {
        return Box.createRigidArea(new Dimension(0, height));
    }

    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    private void setFormEnabled(boolean enabled) {
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        showPasswordBox.setEnabled(enabled);
        loginButton.setText(enabled ? "Sign In" : "Signing in…");
    }

    private void shakeWindow() {
        final Point origin = getLocation();
        final int[] offsets = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        final int[] index   = {0};

        Timer shaker = new Timer(30, null);
        shaker.addActionListener(e -> {
            setLocation(origin.x + offsets[index[0]], origin.y);
            if (++index[0] >= offsets.length) {
                shaker.stop();
                setLocation(origin);
            }
        });
        shaker.start();
    }

    private void enableWindowDrag(JPanel panel) {
        final Point[] dragStart = {null};
        panel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e)  { dragStart[0] = e.getPoint(); }
            public void mouseReleased(MouseEvent e) { dragStart[0] = null; }
        });
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (dragStart[0] != null) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - dragStart[0].x,
                            loc.y + e.getY() - dragStart[0].y);
                }
            }
        });
    }

    private static class RoundedBorder implements javax.swing.border.Border {
        private final Color color;
        private final int   radius;

        RoundedBorder(Color color, int radius) {
            this.color  = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c)          { return new Insets(4,4,4,4); }
        @Override public boolean isBorderOpaque()                      { return false; }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }
}