package com.mycompany.alograthemp.ui;

import com.mycompany.alograthemp.Library;
import com.mycompany.alograthemp.io.DataManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenuGUI extends JFrame
{
    private Library library;

    public MainMenuGUI(Library library) {
        this.library = library;
        setTitle("Library Managment System");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        applyRTL();
        buildUI();
        setVisible(true);
    }

    private void applyRTL() {
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    private void buildUI() {
        // Header
        JLabel title = new JLabel("Welcome", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(30, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        JLabel subtitle = new JLabel("Damascus University - Faculity Of ITE", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        // Buttons Panel
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JButton adminBtn = new JButton("Run as Adminsrtator");
        adminBtn.setFont(new Font("Arial", Font.BOLD, 20));
        adminBtn.setBackground(new Color(0, 0, 139));
        adminBtn.setForeground(Color.WHITE);
        adminBtn.setFocusPainted(false);
        adminBtn.setBorderPainted(false);


        JButton patronBtn = new JButton("Run as Borrower");
        patronBtn.setFont(new Font("Arial", Font.BOLD, 20));
        patronBtn.setBackground(new Color(0, 139, 0));
        patronBtn.setForeground(Color.WHITE );
        patronBtn.setFocusPainted(false);
        patronBtn.setBorderPainted(false);


        JButton exitBtn = new JButton("Exit");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 20));
        exitBtn.setBackground(new Color(139, 0, 0));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFocusPainted(false);
        exitBtn.setBorderPainted(false);


        adminBtn.addActionListener(e -> {
            new AdminGUI(library);
            dispose();
        });

        patronBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Name:", "Log in", JOptionPane.QUESTION_MESSAGE);
            if (name != null && !name.trim().isEmpty()) {
                new PatronGUI(library, name.trim());
                dispose();
            }
        });

        exitBtn.addActionListener(e -> {
            DataManager.saveLibrary(library);
            System.exit(0);
        });

        btnPanel.add(adminBtn);
        btnPanel.add(patronBtn);
        btnPanel.add(exitBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.add(subtitle, BorderLayout.NORTH);
        center.add(btnPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }
}
