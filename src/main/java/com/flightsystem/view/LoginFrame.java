package com.flightsystem.view;

import java.awt.image.BufferedImage;
import com.flightsystem.controller.UserController;
import com.flightsystem.model.User;
import com.flightsystem.service.CaptchaService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField captchaField;
    private JLabel captchaLabel;
    private JButton loginButton;
    private JButton registerButton;
    
    private UserController userController;
    private CaptchaService captchaService;
    private String currentCaptcha;
    
    public LoginFrame() {
        userController = new UserController();
        captchaService = new CaptchaService();
        
        setTitle("航班系统 - 登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
        generateCaptcha();
    }
    
    private void initComponents() {
        // 创建面板
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 邮箱输入
        JLabel emailLabel = new JLabel("邮箱:");
        emailField = new JTextField();
        panel.add(emailLabel);
        panel.add(emailField);
        
        // 密码输入
        JLabel passwordLabel = new JLabel("密码:");
        passwordField = new JPasswordField();
        panel.add(passwordLabel);
        panel.add(passwordField);
        
        // 验证码
        JLabel captchaTextLabel = new JLabel("验证码:");
        
        // 修改这里：重新组织验证码面板布局
        JPanel captchaPanel = new JPanel(new BorderLayout(5, 0));
        captchaField = new JTextField(); // 验证码输入框
        
        // 创建一个新面板来放置验证码图片和刷新按钮
        JPanel captchaImagePanel = new JPanel(new BorderLayout(5, 0));
        captchaLabel = new JLabel();
        captchaLabel.setPreferredSize(new Dimension(120, 40));
        captchaLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                generateCaptcha();
            }
        });
        
        // 将验证码图片放在左侧，刷新按钮放在右侧
        captchaImagePanel.add(captchaLabel, BorderLayout.WEST);
        
        // 将验证码输入框放在左侧，验证码图片和刷新按钮面板放在右侧
        captchaPanel.add(captchaField, BorderLayout.CENTER);
        captchaPanel.add(captchaImagePanel, BorderLayout.EAST);
        
        panel.add(captchaTextLabel);
        panel.add(captchaPanel);
        
        // 登录和注册按钮
        loginButton = new JButton("登录");
        registerButton = new JButton("注册");
        panel.add(loginButton);
        panel.add(registerButton);
        
        // 添加事件监听器
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterFrame();
            }
        });
        
        add(panel);
    }
    
    private void generateCaptcha() {
        // 使用正确的方法名generateCaptchaCode而不是generateCaptcha
        currentCaptcha = captchaService.generateCaptchaCode();
        
        // 生成验证码图片
        BufferedImage captchaImage = captchaService.generateCaptchaImage(currentCaptcha);
        
        // 将图片设置到标签中显示
        ImageIcon icon = new ImageIcon(captchaImage);
        captchaLabel.setIcon(icon);
        captchaLabel.setText(""); // 清除文本，只显示图片
    }
    
    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String captcha = captchaField.getText();
        
        if (email.isEmpty() || password.isEmpty() || captcha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有字段", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        User user = userController.login(email, password, captcha, currentCaptcha);
        
        if (user != null) {
            dispose(); // 关闭登录窗口
            
            if (user.isAdmin()) {
                // 打开管理员界面
                new AdminFrame(user).setVisible(true);
            } else {
                // 打开普通用户界面
                new UserFrame(user).setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "登录失败，请检查邮箱、密码和验证码", "错误", JOptionPane.ERROR_MESSAGE);
            generateCaptcha(); // 刷新验证码
        }
    }
    
    private void openRegisterFrame() {
        new RegisterFrame(this).setVisible(true);
        this.setVisible(false);
    }
}