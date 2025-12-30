package com.accountbook.ui;

import com.accountbook.model.User;
import com.accountbook.service.TransactionService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TransactionFrame extends JFrame {
    private User user;
    private MainFrame mainFrame;
    private TransactionService transactionService;
    private JTextField amountField;
    private JComboBox<String> typeComboBox;
    private JComboBox<String> categoryComboBox;
    private JTextArea notesArea;

    public TransactionFrame(User user, MainFrame mainFrame) {
        this.user = user;
        this.mainFrame = mainFrame;
        this.transactionService = new TransactionService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("记账");
        setSize(350, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("记账", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));

        // 金额
        JLabel amountLabel = new JLabel("金额:");
        amountField = new JTextField();
        amountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 收支类型
        JLabel typeLabel = new JLabel("收支:");
        typeComboBox = new JComboBox<>(new String[]{"支出", "收入"});
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 分类
        JLabel categoryLabel = new JLabel("分类:");
        categoryComboBox = new JComboBox<>();
        categoryLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 备注
        JLabel notesLabel = new JLabel("备注:");
        notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);
        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        notesLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        formPanel.add(amountLabel);
        formPanel.add(amountField);
        formPanel.add(typeLabel);
        formPanel.add(typeComboBox);
        formPanel.add(categoryLabel);
        formPanel.add(categoryComboBox);
        formPanel.add(notesLabel);
        formPanel.add(notesScrollPane);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("保存");
        JButton clearButton = new JButton("清空");
        JButton backButton = new JButton("返回");

        saveButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        clearButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        backButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        saveButton.addActionListener(new SaveButtonListener());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> {
            mainFrame.refreshData();
            dispose();
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加类型变化监听器来更新分类
        typeComboBox.addActionListener(e -> updateCategories());
        updateCategories(); // 初始化分类

        add(mainPanel);
    }

    private void updateCategories() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        categoryComboBox.removeAllItems();

        var categories = user.getCategoriesByType(selectedType);
        for (var category : categories) {
            categoryComboBox.addItem(category.getName());
        }
    }

    private void clearForm() {
        amountField.setText("");
        notesArea.setText("");
        typeComboBox.setSelectedIndex(0);
        updateCategories();
    }

    private class SaveButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                double amount = Double.parseDouble(amountField.getText());
                String type = (String) typeComboBox.getSelectedItem();
                String category = (String) categoryComboBox.getSelectedItem();
                String notes = notesArea.getText().trim();

                if (amount <= 0) {
                    JOptionPane.showMessageDialog(TransactionFrame.this,
                            "金额必须大于0", "输入错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (category == null) {
                    JOptionPane.showMessageDialog(TransactionFrame.this,
                            "请选择分类", "输入错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (notes.isEmpty()) {
                    notes = "无备注";
                }

                boolean success = transactionService.addTransaction(user, amount, type, category, notes);

                if (success) {
                    JOptionPane.showMessageDialog(TransactionFrame.this, "记账成功！");
                    clearForm();

                    // 检查预算超支
                    if ("支出".equals(type)) {
                        double currentSpending = user.getTotalExpense();
                        double budget = user.getMonthlyBudget();
                        if (user.isEnableAlert() && currentSpending > budget) {
                            JOptionPane.showMessageDialog(TransactionFrame.this,
                                    "⚠️ 预算超支提醒！\n当前支出: " + currentSpending +
                                            "\n预算: " + budget, "超支提醒", JOptionPane.WARNING_MESSAGE);
                        }
                    }

                } else {
                    JOptionPane.showMessageDialog(TransactionFrame.this,
                            "记账失败，请检查输入", "错误", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(TransactionFrame.this,
                        "请输入有效的金额", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}