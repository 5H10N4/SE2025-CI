package com.accountbook;

import com.accountbook.model.User;
import com.accountbook.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 创建默认用户
        User user = new User("默认用户");

        // 在事件分发线程中启动GUI
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);
        });
    }
}