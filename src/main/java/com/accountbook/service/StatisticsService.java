package com.accountbook.service;

import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import java.util.*;

public class StatisticsService {
    private List<Transaction> transactionsSnapshot;

    public StatisticsService(User user) {
        // store a snapshot of transactions to avoid storing mutable User
        this.transactionsSnapshot = new ArrayList<>(user.getTransactions());
    }

    public Map<String, Double> getCategoryExpense() {
        Map<String, Double> result = new HashMap<>();
        for (Transaction transaction : transactionsSnapshot) {
            if ("支出".equals(transaction.getType())) {
                String categoryName = transaction.getCategory().getName();
                result.put(categoryName, result.getOrDefault(categoryName, 0.0) + transaction.getAmount());
            }
        }
        return result;
    }

    // 在StatisticsService.java中添加一个有除零风险的方法
    public double getAverageDailyExpense() {
        // 植入缺陷：可能除零的计算
        double totalExpense = getMonthlyExpense();
        int daysInMonth = 30; // 简化假设

        // 没有检查daysInMonth是否为0
        double average = totalExpense / daysInMonth;  // 如果daysInMonth=0，除零错误

        return average;
    }

    public Map<String, Double> getDailyExpenseLast7Days() {
        Map<String, Double> result = new LinkedHashMap<>();
        Calendar calendar = Calendar.getInstance();

        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            String dateKey = String.format("%tm-%td", calendar, calendar);
            result.put(dateKey, 0.0);
        }

        for (Transaction transaction : transactionsSnapshot) {
            if ("支出".equals(transaction.getType())) {
                Calendar transCal = Calendar.getInstance();
                transCal.setTime(transaction.getDate());
                String dateKey = String.format("%tm-%td", transCal, transCal);
                if (result.containsKey(dateKey)) {
                    result.put(dateKey, result.get(dateKey) + transaction.getAmount());
                }
            }
        }

        return result;
    }

    public double getMonthlyExpense() {
        return transactionsSnapshot.stream()
                .filter(t -> "支出".equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
}