package com.accountbook.ui;

import com.accountbook.model.User;
import com.accountbook.service.StatisticsService;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class StatisticsFrame extends JFrame {
    private User user;
    private StatisticsService statisticsService;


    public StatisticsFrame(User user) {
        this.user = user;
        this.statisticsService = new StatisticsService(user);
        initializeUI();
    }

    private void initializeUI() {
        setTitle("统计");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("消费统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 分类统计标签页
        tabbedPane.addTab("分类统计", createCategoryStatsPanel());

        // 每日统计标签页
        tabbedPane.addTab("每日统计", createDailyStatsPanel());

        // 月度统计标签页
        tabbedPane.addTab("月度统计", createMonthlyStatsPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton exportButton = new JButton("导出数据");
        JButton closeButton = new JButton("关闭");

        exportButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        exportButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "导出功能待实现"));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(exportButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createCategoryStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("支出分类比例", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        // 获取分类统计数据
        Map<String, Double> categoryStats = statisticsService.getCategoryExpense();

        if (categoryStats.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无支出数据", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            panel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            // 创建分类统计列表
            JPanel statsPanel = new JPanel();
            statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));

            double totalExpense = user.getTotalExpense();

            for (Map.Entry<String, Double> entry : categoryStats.entrySet()) {
                String category = entry.getKey();
                double amount = entry.getValue();
                double percentage = totalExpense > 0 ? (amount / totalExpense) * 100 : 0;

                JPanel itemPanel = new JPanel(new BorderLayout());
                itemPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

                JLabel categoryLabel = new JLabel(category);
                JLabel amountLabel = new JLabel(String.format("%.2f (%.1f%%)", amount, percentage));

                categoryLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
                amountLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
                amountLabel.setForeground(Color.RED);

                itemPanel.add(categoryLabel, BorderLayout.WEST);
                itemPanel.add(amountLabel, BorderLayout.EAST);

                statsPanel.add(itemPanel);
                statsPanel.add(new JSeparator());
            }

            // 总计
            JPanel totalPanel = new JPanel(new BorderLayout());
            totalPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
            JLabel totalLabel = new JLabel("总支出:");
            JLabel totalAmount = new JLabel(String.format("%.2f", totalExpense));

            totalLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            totalAmount.setFont(new Font("微软雅黑", Font.BOLD, 16));
            totalAmount.setForeground(Color.RED);

            totalPanel.add(totalLabel, BorderLayout.WEST);
            totalPanel.add(totalAmount, BorderLayout.EAST);

            statsPanel.add(totalPanel);

            panel.add(new JScrollPane(statsPanel), BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel createDailyStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("近7日支出趋势", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        // 获取每日统计数据
        Map<String, Double> dailyStats = statisticsService.getDailyExpenseLast7Days();

        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));

        for (Map.Entry<String, Double> entry : dailyStats.entrySet()) {
            String date = entry.getKey();
            double amount = entry.getValue();

            JPanel itemPanel = new JPanel(new BorderLayout());
            itemPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

            JLabel dateLabel = new JLabel(date);
            JLabel amountLabel = new JLabel(String.format("%.2f", amount));

            dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            amountLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            amountLabel.setForeground(amount > 0 ? Color.RED : Color.GRAY);

            itemPanel.add(dateLabel, BorderLayout.WEST);
            itemPanel.add(amountLabel, BorderLayout.EAST);

            statsPanel.add(itemPanel);
            statsPanel.add(new JSeparator());
        }

        panel.add(new JScrollPane(statsPanel), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMonthlyStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("月度统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        double totalIncome = user.getTotalIncome();
        double totalExpense = user.getTotalExpense();
        double balance = user.getBalance();
        double budget = user.getMonthlyBudget();
        double progress = user.getMonthlyBudget() == 0 ? 0 : (user.getTotalExpense() / user.getMonthlyBudget()) * 100;

        addStatItem(statsPanel, "总收入:", String.format("%.2f", totalIncome), Color.GREEN);
        addStatItem(statsPanel, "总支出:", String.format("%.2f", totalExpense), Color.RED);
        addStatItem(statsPanel, "本月结余:", String.format("%.2f", balance),
                balance >= 0 ? Color.BLUE : Color.RED);
        addStatItem(statsPanel, "预算进度:", String.format("%.1f%%", progress),
                progress > 100 ? Color.RED : Color.ORANGE);

        panel.add(statsPanel, BorderLayout.CENTER);

        // 预算提醒
        if (user.isEnableAlert() && progress >= user.getAlertThreshold()) {
            JLabel alertLabel = new JLabel("⚠️ 预算提醒: 支出已达到预算的 " + String.format("%.1f", progress) + "%", JLabel.CENTER);
            alertLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            alertLabel.setForeground(Color.RED);
            alertLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
            panel.add(alertLabel, BorderLayout.SOUTH);
        }

        return panel;
    }

    private void addStatItem(JPanel panel, String label, String value, Color color) {
        JLabel nameLabel = new JLabel(label);
        JLabel valueLabel = new JLabel(value);

        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        valueLabel.setForeground(color);

        panel.add(nameLabel);
        panel.add(valueLabel);
    }
}