package com.signatureapp;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Memory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;

public class SignatureApp {

    // =========================
    // NATIVE DEVICE INTERFACE
    // =========================
    public interface FP430S extends Library {
        FP430S INSTANCE = Native.load("FP430S", FP430S.class);

        int USB_Open();

        int USB_Close();

        int Lib_GetSignature(int encryptType, Memory buffer, int timeout);
    }

    // =========================
    // UI COMPONENTS
    // =========================
    private JFrame frame;
    private JLabel preview;
    private JTextArea logArea;
    private JLabel statusBar;

    private JButton openBtn, captureBtn, closeBtn, saveBtn;

    private boolean deviceConnected = false;
    private byte[] signatureImage;

    // =========================
    // START APP
    // =========================
    public SignatureApp() {
        initUI();
    }

    // =========================
    // UI LAYOUT
    // =========================
    private void initUI() {

        frame = new JFrame("Signature Capture Terminal");
        frame.setSize(1100, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        frame.add(buildSidebar(), BorderLayout.WEST);
        frame.add(buildMainPanel(), BorderLayout.CENTER);
        frame.add(buildLogPanel(), BorderLayout.EAST);
        frame.add(buildStatusBar(), BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        java.net.URL url = getClass().getResource("/logo.jpg");

        if (url != null) {
            frame.setIconImage(new ImageIcon(url).getImage());
        }
    }

    // =========================
    // SIDEBAR CONTROLS
    // =========================
    private JPanel buildSidebar() {

        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setLayout(new GridLayout(10, 1, 10, 10));

        JLabel title = new JLabel("Actions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        openBtn = new JButton("Connect Device");
        captureBtn = new JButton("Capture Signature");
        closeBtn = new JButton("Disconnect Device");
        saveBtn = new JButton("Save Signature");

        styleButton(openBtn);
        styleButton(captureBtn);
        styleButton(closeBtn);
        styleButton(saveBtn);

        openBtn.addActionListener(e -> connectDevice());
        captureBtn.addActionListener(e -> captureSignature());
        closeBtn.addActionListener(e -> disconnectDevice());
        saveBtn.addActionListener(e -> saveSignature());

        panel.add(title);
        panel.add(openBtn);
        panel.add(captureBtn);
        panel.add(closeBtn);
        panel.add(saveBtn);

        return panel;
    }

    // =========================
    // MAIN PREVIEW AREA
    // =========================
    private JPanel buildMainPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel("Signature Preview");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));

        preview = new JLabel("No signature captured yet", SwingConstants.CENTER);
        preview.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        preview.setForeground(Color.GRAY);

        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        card.setBackground(Color.WHITE);

        card.add(preview, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // LOG PANEL
    // =========================
    private JPanel buildLogPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Activity");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // STATUS BAR
    // =========================
    private JPanel buildStatusBar() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(new EmptyBorder(5, 10, 5, 10));

        statusBar = new JLabel("Ready to connect device");
        statusBar.setForeground(Color.WHITE);

        panel.add(statusBar, BorderLayout.WEST);

        return panel;
    }

    // =========================
    // BUTTON STYLE
    // =========================
    private void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 130, 230));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    // =========================
    // DEVICE CONNECTION
    // =========================
    private void connectDevice() {

        int code = FP430S.INSTANCE.USB_Open();
        deviceConnected = (code == 0);

        String msg = deviceConnected
                ? "Device connected successfully"
                : "Device not detected. Please check connection";

        log(msg);
        setStatus(msg);
    }

    // =========================
    // CAPTURE SIGNATURE
    // =========================
    private void captureSignature() {

        if (!deviceConnected) {
            setStatus("Please connect the signature device first");
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {

                try {

                    setStatus("Waiting for signature input...");

                    Memory buffer = new Memory(1024 * 400);

                    int code = FP430S.INSTANCE.Lib_GetSignature(
                            1,
                            buffer,
                            120000);

                    String msg;

                    switch (code) {
                        case 0:
                            msg = "Signature captured successfully";
                            break;
                        case -1:
                            msg = "No signature detected. Please try again";
                            break;
                        case -2:
                            msg = "Capture timed out. Please retry";
                            break;
                        default:
                            msg = "Unable to capture signature. Please retry";
                    }

                    log(msg);

                    byte[] data = buffer.getByteArray(0, (int) buffer.size());
                    extractImage(data);

                    setStatus(msg);

                } catch (Exception e) {
                    log("Unexpected error while capturing signature");
                    setStatus("Something went wrong. Please retry");
                }
            }
        }).start();
    }

    // =========================
    // DEVICE DISCONNECT
    // =========================
    private void disconnectDevice() {

        int code = FP430S.INSTANCE.USB_Close();
        deviceConnected = false;

        String msg = (code == 0)
                ? "Device disconnected safely"
                : "Error while disconnecting device";

        log(msg);
        setStatus(msg);
    }

    // =========================
    // IMAGE HANDLING
    // =========================
    private void extractImage(byte[] buffer) {

        try {

            int len1 = ((buffer[0] & 0xff) << 16)
                    | ((buffer[1] & 0xff) << 8)
                    | (buffer[2] & 0xff);

            int len2 = ((buffer[3] & 0xff) << 16)
                    | ((buffer[4] & 0xff) << 8)
                    | (buffer[5] & 0xff);

            signatureImage = Arrays.copyOfRange(buffer, 6 + len1, 6 + len1 + len2);

            ImageIcon icon = new ImageIcon(signatureImage);
            Image img = icon.getImage().getScaledInstance(650, 350, Image.SCALE_SMOOTH);

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    preview.setText("");
                    preview.setIcon(new ImageIcon(img));
                }
            });

        } catch (Exception e) {
            log("Unable to display signature image");
            setStatus("Signature received but could not be displayed");
        }
    }

    // =========================
    // SAVE SIGNATURE
    // =========================
    private void saveSignature() {

        if (signatureImage == null) {
            setStatus("No signature available to save");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Signature");
        chooser.setSelectedFile(new File("signature.jpg"));

        int result = chooser.showSaveDialog(frame);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            // =========================
            // FORCE .JPG EXTENSION
            // =========================
            String path = file.getAbsolutePath();

            if (!path.toLowerCase().endsWith(".jpg") &&
                    !path.toLowerCase().endsWith(".jpeg")) {
                file = new File(path + ".jpg");
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(signatureImage);
                setStatus("Signature saved successfully");
                log("Saved to: " + file.getAbsolutePath());
            } catch (Exception e) {
                log("Failed to save signature");
                setStatus("Could not save file");
            }
        }
    }

    // =========================
    // HELPERS
    // =========================
    private void log(String msg) {
        logArea.append(msg + "\n");
    }

    private void setStatus(String msg) {
        statusBar.setText(msg);
    }

    // =========================
    // MAIN
    // =========================
    public static void main(String[] args) {

        SplashScreen splash = new SplashScreen();

        splash.startLoading(new Runnable() {
            @Override
            public void run() {
                new SignatureApp();
            }
        });
    }
}