package com.signatureapp;

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JWindow {

    private JLabel statusLabel;

    public SplashScreen() {

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // =========================
        // LOGO
        // =========================
        JLabel logo = new JLabel(
                new ImageIcon(
                        new ImageIcon(getClass().getResource("/logo.jpg"))
                                .getImage()
                                .getScaledInstance(180, 180, Image.SCALE_SMOOTH)));
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        // =========================
        // TITLE
        // =========================
        JLabel title = new JLabel("Signature Studio Pro", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        // =========================
        // STATUS TEXT
        // =========================
        statusLabel = new JLabel("Loading", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(logo, BorderLayout.NORTH);
        panel.add(title, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        add(panel);

        setSize(400, 300);
        setLocationRelativeTo(null);
    }

    // =========================
    // ANIMATION LOOP
    // =========================
    public void startLoading(Runnable onFinish) {

        setVisible(true);

        new Thread(() -> {

            String[] dots = { "", ".", "..", "...", "....", "....." };

            try {
                for (int i = 0; i < 20; i++) {

                    String text = "Loading" + dots[i % dots.length];

                    SwingUtilities.invokeLater(() -> statusLabel.setText(text));

                    Thread.sleep(200);
                }

            } catch (InterruptedException ignored) {
            }

            SwingUtilities.invokeLater(() -> {
                setVisible(false);
                dispose();
                onFinish.run();
            });

        }).start();
    }
}