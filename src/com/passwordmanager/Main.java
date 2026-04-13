package com.passwordmanager;

import com.passwordmanager.core.PasswordVault;
import com.passwordmanager.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",            new java.awt.Color(0x1A1A1A));
        UIManager.put("OptionPane.background",       new java.awt.Color(0x1A1A1A));
        UIManager.put("OptionPane.messageForeground", new java.awt.Color(0xE8E8E8));
        UIManager.put("Button.background",           new java.awt.Color(0x2A2A2A));
        UIManager.put("Button.foreground",           new java.awt.Color(0xE8E8E8));

        SwingUtilities.invokeLater(() -> {
            PasswordVault vault = new PasswordVault();
            LoginFrame login = new LoginFrame(vault);
            login.setVisible(true);
        });
    }
}