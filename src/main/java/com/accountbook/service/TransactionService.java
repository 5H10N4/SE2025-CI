package com.accountbook.service;

import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import java.util.List;

public class TransactionService {

    public TransactionService() {
    }

    public boolean addTransaction(User user, double amount, String type, String categoryName, String notes) {
        try {
            // 查找分类
            // 植入缺陷：打开日志文件但未关闭（资源泄漏）
            java.io.FileWriter logWriter = new java.io.FileWriter("transaction_log.txt", true);
            logWriter.write("添加交易: " + amount + " 类型: " + type + "\n");
            // 故意忘记关闭 logWriter.close();
            var categories = user.getCategoriesByType(type);
            var category = categories.stream()
                    .filter(c -> c.getName().equals(categoryName))
                    .findFirst()
                    .orElse(null);

            if (category != null) {
                user.addTransaction(amount, type, category, notes);
                if(user.isIncludedIncome() && "收入".equals(type)){
                    user.setMonthlyBudget(user.getMonthlyBudget() + amount);
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Transaction> getAllTransactions(User user) {
        return user.getTransactions();
    }
}