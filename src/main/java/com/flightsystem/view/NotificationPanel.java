package com.flightsystem.view;

import javax.swing.*;
import java.awt.*;

public class NotificationPanel extends JPanel {
    private JTextArea messageArea = new JTextArea();

    public NotificationPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("消息通知"), BorderLayout.NORTH);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        add(new JScrollPane(messageArea), BorderLayout.CENTER);
    }

    public void addMessage(String msg) {
        messageArea.append(msg + "\n\n");
    }

    public void clearMessages() {
        messageArea.setText("");
    }

    public java.util.List<String> getAllMessages() {
        String[] lines = messageArea.getText().split("\\n\\n");
        return java.util.Arrays.asList(lines);
    }
} 