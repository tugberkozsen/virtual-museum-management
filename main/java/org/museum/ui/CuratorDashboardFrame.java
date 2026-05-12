package org.museum.ui;

import org.museum.model.User;
import javax.swing.*;
import java.awt.*;

public class CuratorDashboardFrame extends JFrame {
    private User loggedInUser;

    public CuratorDashboardFrame(User user) {
        this.loggedInUser = user;

        setTitle("Museum Management System - Curator Dashboard | Welcome, " + user.getFullName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Ekranın ortasında açılması için

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        tabbedPane.addTab("🎨 Artifact Management", new ArtifactPanel());
        tabbedPane.addTab("🏛️ Exhibition Management", new ExhibitionPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }
}