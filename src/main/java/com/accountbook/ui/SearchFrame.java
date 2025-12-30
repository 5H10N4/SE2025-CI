package com.accountbook.ui;

import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import com.accountbook.service.SearchService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class SearchFrame extends JFrame {
    private User user;
    private SearchService searchService;

    private JTextField keywordField;
    private JComboBox<String> categoryComboBox;
    private JComboBox<String> typeComboBox;
    private JComboBox<String> dateRangeComboBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel resultCountLabel;

    public SearchFrame(User user) {
        this.user = user;
        this.searchService = new SearchService(user);
        initializeUI();
    }

    private void initializeUI() {
        setTitle("查找交易记录");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 标题
        JLabel titleLabel = new JLabel("查找交易记录", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 搜索条件面板
        mainPanel.add(createSearchPanel(), BorderLayout.NORTH);

        // 结果表格
        mainPanel.add(createResultPanel(), BorderLayout.CENTER);

        // 底部按钮
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        add(mainPanel);

        // 初始搜索
        performSearch();
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        searchPanel.setBorder(BorderFactory.createTitledBorder("搜索条件"));

        // 第一行：关键词和分类
        JLabel keywordLabel = new JLabel("关键词:");
        keywordField = new JTextField();
        keywordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JLabel categoryLabel = new JLabel("分类:");
        categoryComboBox = new JComboBox<>();
        categoryComboBox.addItem("全部");
        for (var category : user.getCategories()) {
            categoryComboBox.addItem(category.getName());
        }
        categoryLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        // 第二行：类型和日期范围
        JLabel typeLabel = new JLabel("类型:");
        typeComboBox = new JComboBox<>(new String[]{"全部", "收入", "支出"});
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JLabel dateLabel = new JLabel("日期范围:");
        dateRangeComboBox = new JComboBox<>(new String[]{
                "全部", "今天", "最近7天", "最近30天", "本月", "上月"
        });
        dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        // 添加搜索按钮
        JButton searchButton = new JButton("搜索");
        searchButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchButton.addActionListener(e -> performSearch());

        JButton resetButton = new JButton("重置");
        resetButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resetButton.addActionListener(e -> resetSearch());

        searchPanel.add(keywordLabel);
        searchPanel.add(keywordField);
        searchPanel.add(categoryLabel);
        searchPanel.add(categoryComboBox);
        searchPanel.add(typeLabel);
        searchPanel.add(typeComboBox);
        searchPanel.add(dateLabel);
        searchPanel.add(dateRangeComboBox);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(searchButton);
        buttonPanel.add(resetButton);

        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.add(searchPanel, BorderLayout.CENTER);
        containerPanel.add(buttonPanel, BorderLayout.SOUTH);

        return containerPanel;
    }

    private JPanel createResultPanel() {
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("搜索结果"));

        // 创建表格模型
        String[] columnNames = {"ID", "日期", "类型", "分类", "金额", "备注"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 使表格不可编辑
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resultTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        resultTable.setRowHeight(25);

        // 设置列宽
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(resultTable);

        // 结果计数标签
        resultCountLabel = new JLabel("找到 0 条记录");
        resultCountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resultCountLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        resultPanel.add(scrollPane, BorderLayout.CENTER);
        resultPanel.add(resultCountLabel, BorderLayout.SOUTH);

        return resultPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton exportButton = new JButton("导出结果");
        JButton closeButton = new JButton("关闭");

        exportButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        exportButton.addActionListener(e -> exportResults());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(exportButton);
        buttonPanel.add(closeButton);

        return buttonPanel;
    }

    private void performSearch() {
        // 获取搜索条件
        String keyword = keywordField.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String type = (String) typeComboBox.getSelectedItem();

        // 处理日期范围
        Date startDate = null;
        Date endDate = null;
        String dateRange = (String) dateRangeComboBox.getSelectedItem();

        if (!"全部".equals(dateRange)) {
            Calendar calendar = Calendar.getInstance();
            endDate = calendar.getTime();

            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            switch (dateRange) {
                case "今天":
                    startDate = calendar.getTime();
                    break;
                case "最近7天":
                    calendar.add(Calendar.DAY_OF_YEAR, -6);
                    startDate = calendar.getTime();
                    break;
                case "最近30天":
                    calendar.add(Calendar.DAY_OF_YEAR, -29);
                    startDate = calendar.getTime();
                    break;
                case "本月":
                    calendar.set(Calendar.DAY_OF_MONTH, 1);
                    startDate = calendar.getTime();
                    break;
                case "上月":
                    calendar.add(Calendar.MONTH, -1);
                    calendar.set(Calendar.DAY_OF_MONTH, 1);
                    startDate = calendar.getTime();
                    calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
                    endDate = calendar.getTime();
                    break;
            }
        }

        // 执行搜索
        List<Transaction> results = searchService.comprehensiveSearch(keyword, category, type, startDate, endDate);

        // 更新表格
        updateResultTable(results);
    }

    private void updateResultTable(List<Transaction> transactions) {
        tableModel.setRowCount(0);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Transaction transaction : transactions) {
            Object[] rowData = {
                    transaction.getId(),
                    dateFormat.format(transaction.getDate()),
                    transaction.getType(),
                    transaction.getCategory().getName(),
                    String.format("%.2f", transaction.getAmount()),
                    transaction.getNotes()
            };
            tableModel.addRow(rowData);
        }

        // 更新结果计数
        resultCountLabel.setText(String.format("找到 %d 条记录", transactions.size()));
    }

    private void resetSearch() {
        keywordField.setText("");
        categoryComboBox.setSelectedIndex(0);
        typeComboBox.setSelectedIndex(0);
        dateRangeComboBox.setSelectedIndex(0);
        performSearch();
    }

    private void exportResults() {
        JOptionPane.showMessageDialog(this,
                "导出功能待实现\n可将表格数据导出为CSV或Excel格式",
                "导出功能", JOptionPane.INFORMATION_MESSAGE);
    }
}