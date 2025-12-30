package com.accountbook.ui;

import com.accountbook.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BudgetFrame extends JFrame {
    private User user;
    private MainFrame mainFrame;
    private JTextField budgetField;
    private JTextField thresholdField;
    private JCheckBox incomeCheckBox;
    private JCheckBox alertCheckBox;

    public BudgetFrame(User user, MainFrame mainFrame) {
        this.user = user;
        this.mainFrame = mainFrame;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("预算设置");
        setSize(350, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("预算设置", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 15));

        // 当前预算
        JPanel currentBudgetPanel = new JPanel(new BorderLayout());
        JLabel currentLabel = new JLabel("当前每月预算:");
        JLabel currentAmount = new JLabel(String.format("%.2f", user.getMonthlyBudget()));
        currentLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        currentAmount.setFont(new Font("微软雅黑", Font.BOLD, 16));
        currentAmount.setForeground(Color.BLUE);
        currentBudgetPanel.add(currentLabel, BorderLayout.WEST);
        currentBudgetPanel.add(currentAmount, BorderLayout.EAST);

        // 修改预算
        JPanel budgetPanel = new JPanel(new BorderLayout());
        JLabel budgetLabel = new JLabel("修改每月预算:");
        budgetField = new JTextField();
        budgetField.setText(String.valueOf(user.getMonthlyBudget()));
        budgetLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        budgetPanel.add(budgetLabel, BorderLayout.WEST);
        budgetPanel.add(budgetField, BorderLayout.CENTER);

        // 收入加入预算
        incomeCheckBox = new JCheckBox("收入加入预算");
        incomeCheckBox.setSelected(user.isIncludeIncome());
        incomeCheckBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 超支提醒
        alertCheckBox = new JCheckBox("开启超支提醒");
        alertCheckBox.setSelected(user.isEnableAlert());
        alertCheckBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 提醒阈值
        JPanel thresholdPanel = new JPanel(new BorderLayout());
        JLabel thresholdLabel = new JLabel("当支出达到预算的:");
        thresholdField = new JTextField();
        thresholdField.setText(String.valueOf(user.getAlertThreshold()));
        JLabel percentLabel = new JLabel("%时提醒");
        thresholdLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        percentLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JPanel thresholdInputPanel = new JPanel(new FlowLayout());
        thresholdInputPanel.add(thresholdField);
        thresholdInputPanel.add(percentLabel);

        thresholdPanel.add(thresholdLabel, BorderLayout.WEST);
        thresholdPanel.add(thresholdInputPanel, BorderLayout.CENTER);

        formPanel.add(currentBudgetPanel);
        formPanel.add(budgetPanel);
        formPanel.add(incomeCheckBox);
        formPanel.add(alertCheckBox);
        formPanel.add(thresholdPanel);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("保存设置");
        JButton backButton = new JButton("返回主页");

        saveButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        backButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        saveButton.addActionListener(new SaveButtonListener());
        backButton.addActionListener(e -> {
            mainFrame.refreshData();
            dispose();
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private class SaveButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                double newBudget = Double.parseDouble(budgetField.getText());
                double newThreshold = Double.parseDouble(thresholdField.getText());

                if (newBudget < 0 || newThreshold < 0 || newThreshold > 100) {
                    JOptionPane.showMessageDialog(BudgetFrame.this,
                            "请输入有效的数值（预算≥0，阈值0-100）", "输入错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                user.setMonthlyBudget(newBudget);
                user.setIncludeIncome(incomeCheckBox.isSelected());
                user.setEnableAlert(alertCheckBox.isSelected());
                user.setAlertThreshold(newThreshold);

                JOptionPane.showMessageDialog(BudgetFrame.this, "预算设置保存成功！");
                mainFrame.refreshData();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(BudgetFrame.this,
                        "请输入有效的数字", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}