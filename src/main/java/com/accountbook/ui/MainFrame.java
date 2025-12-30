package com.accountbook.ui;

import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private User user;

    public MainFrame(User user) {
        this.user = user;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("个人记账本");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 600);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());

        // 顶部信息面板
        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        double balance = user.getBalance();
        double budget = user.getMonthlyBudget();
        double expense = user.getTotalExpense();
        double todayExpense = user.getTodayExpense();

        JLabel balanceLabel = new JLabel(String.format("本月结余: %.2f", balance), JLabel.CENTER);
        JLabel budgetLabel = new JLabel(String.format("预算: %.2f  支出: %.2f", budget, expense), JLabel.CENTER);
        JLabel todayLabel = new JLabel(String.format("今日支出: -%.2f", todayExpense), JLabel.CENTER);

        balanceLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        budgetLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        todayLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 设置颜色
        balanceLabel.setForeground(balance >= 0 ? Color.BLACK : Color.RED);
        todayLabel.setForeground(Color.RED);

        infoPanel.add(balanceLabel);
        infoPanel.add(budgetLabel);
        infoPanel.add(todayLabel);

        // 交易记录列表
        JPanel transactionPanel = createTransactionList();

        // 底部导航按钮
        JPanel navPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton budgetBtn = new JButton("预算");
        JButton transactionBtn = new JButton("记账");
        JButton statsBtn = new JButton("统计");
        JButton searchBtn = new JButton("查找");

        // 设置按钮样式
        Font buttonFont = new Font("微软雅黑", Font.PLAIN, 14);
        budgetBtn.setFont(buttonFont);
        transactionBtn.setFont(buttonFont);
        statsBtn.setFont(buttonFont);
        searchBtn.setFont(buttonFont);

        navPanel.add(budgetBtn);
        navPanel.add(transactionBtn);
        navPanel.add(statsBtn);
        navPanel.add(searchBtn);

        // 添加事件监听
        budgetBtn.addActionListener(e -> new BudgetFrame(user, this).setVisible(true));
        transactionBtn.addActionListener(e -> new TransactionFrame(user, this).setVisible(true));
        statsBtn.addActionListener(e -> new StatisticsFrame(user).setVisible(true));
        searchBtn.addActionListener(e-> new SearchFrame(user).setVisible(true));

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(transactionPanel), BorderLayout.CENTER);
        mainPanel.add(navPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createTransactionList() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("最近交易记录"));

        var transactions = user.getTransactions();

        if (transactions.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无交易记录", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            panel.add(emptyLabel);
        } else {
            // 显示最近5条记录
            int count = Math.min(5, transactions.size());
            for (int i = transactions.size() - 1; i >= transactions.size() - count && i >= 0; i--) {
                Transaction t = transactions.get(i);
                JPanel itemPanel = new JPanel(new BorderLayout());
                itemPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                JLabel categoryLabel = new JLabel(t.getCategory().getName());
                JLabel amountLabel = new JLabel(String.format("%s%.2f",
                        "支出".equals(t.getType()) ? "-" : "+", t.getAmount()));
                JLabel noteLabel = new JLabel(t.getNotes(), JLabel.RIGHT);

                categoryLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
                amountLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
                noteLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

                // 设置金额颜色
                amountLabel.setForeground("支出".equals(t.getType()) ? Color.RED : Color.GREEN);

                itemPanel.add(categoryLabel, BorderLayout.WEST);
                itemPanel.add(amountLabel, BorderLayout.CENTER);
                itemPanel.add(noteLabel, BorderLayout.EAST);

                panel.add(itemPanel);
                panel.add(new JSeparator());
            }
        }

        return panel;
    }

    // 刷新数据显示
    public void refreshData() {
        getContentPane().removeAll();
        initializeUI();
        revalidate();
        repaint();
    }
}