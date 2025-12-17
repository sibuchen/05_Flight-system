package com.flightsystem.view;

import com.flightsystem.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JTextField phoneField;
    private JButton registerButton;
    private JButton cancelButton;
    private UserService userService;
    private JFrame parentFrame;

    public RegisterFrame(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        userService = new UserService();
        setTitle("用户注册");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("用户名:"));
        usernameField = new JTextField();
        panel.add(usernameField);
        panel.add(new JLabel("密码:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);
        panel.add(new JLabel("邮箱:"));
        emailField = new JTextField();
        panel.add(emailField);
        panel.add(new JLabel("电话:"));
        phoneField = new JTextField();
        panel.add(phoneField);
        registerButton = new JButton("注册");
        cancelButton = new JButton("取消");
        panel.add(registerButton);
        panel.add(cancelButton);
        add(panel);
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });
        cancelButton.addActionListener(e -> dispose());
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！");
            return;
        }
        boolean success = userService.register(username, password, email, phone);
        if (success) {
            JOptionPane.showMessageDialog(this, "注册成功，请登录！");
            dispose();
            if (parentFrame != null) {
                parentFrame.setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "注册失败，用户名可能已存在！");
        }
    }
}