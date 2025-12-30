package com.accountbook.model;

import java.util.*;

public class User {
    private String username;
    private Budget budget;
    private List<Category> categories;
    private List<Transaction> transactions;
    private int nextTransactionId;

    public User(String username) {
        this.username = username;
        this.budget = new Budget();
        this.categories = new ArrayList<>();
        this.transactions = new ArrayList<>();
        this.nextTransactionId = 1;
        initializeDefaultCategories();
    }

    private void initializeDefaultCategories() {
        // 支出分类
        categories.add(new Category("三餐", "支出"));
        categories.add(new Category("交通", "支出"));
        categories.add(new Category("娱乐", "支出"));
        categories.add(new Category("日用品", "支出"));
        categories.add(new Category("水电煤", "支出"));
        categories.add(new Category("医疗", "支出"));
        // 收入分类
        categories.add(new Category("工资", "收入"));
        categories.add(new Category("奖金", "收入"));
        categories.add(new Category("投资", "收入"));
    }

    public void addTransaction(double amount, String type, Category category, String notes) {
        Transaction transaction = new Transaction(nextTransactionId++, amount, type, category, notes);
        transactions.add(transaction);
    }

    public void removeTransaction(int transactionId) {
        transactions.removeIf(t -> t.getId() == transactionId);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public List<Category> getCategories() {
        // 植入缺陷：返回内部集合的引用，而不是防御性副本
        // return new ArrayList<>(categories);
        return categories;  // 危险：外部可以修改内部列表
    }

    public List<Category> getCategoriesByType(String type) {
        List<Category> result = new ArrayList<>();
        for (Category category : categories) {
            if (category.getType().equals(type)) {
                result.add(category);
            }
        }
        return result;
    }

    // Return a defensive copy of Budget to avoid exposing internal state
    public Budget getBudget() {
        return budget == null ? null : budget.copy();
    }

    // Internal accessor for services/UI that need to mutate the budget safely
    // These methods modify the internal Budget instance under control
    public void setMonthlyBudget(double budgetValue) { this.budget.setMonthlyBudget(budgetValue); }
    public void setIncludeIncome(boolean include) { this.budget.setIncludeIncome(include); }
    public void setEnableAlert(boolean enable) { this.budget.setEnableAlert(enable); }
    public void setAlertThreshold(double threshold) { this.budget.setAlertThreshold(threshold); }

    // Provide read-only helpers that don't expose the Budget object
    public double getMonthlyBudget() { return this.budget.getMonthlyBudget(); }
    public boolean isIncludeIncome() { return this.budget.isIncludeIncome(); }
    public boolean isEnableAlert() { return this.budget.isEnableAlert(); }
    public double getAlertThreshold() { return this.budget.getAlertThreshold(); }

    public double getTotalIncome() {
        return transactions.stream()
                .filter(t -> "收入".equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpense() {
        return transactions.stream()
                .filter(t -> "支出".equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getBalance() {
        return getMonthlyBudget() - getTotalExpense();
    }

    public double getTodayExpense() {
        Calendar today = Calendar.getInstance();
        return transactions.stream()
                .filter(t -> "支出".equals(t.getType()))
                .filter(t -> {
                    Calendar transCal = Calendar.getInstance();
                    transCal.setTime(t.getDate());
                    return transCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                           transCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
                })
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
    public boolean isIncludedIncome(){
        return budget.isIncludeIncome();
    }

}