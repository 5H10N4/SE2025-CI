package com.accountbook.model;

public class Budget {
    private double monthlyBudget;
    private boolean includeIncome;
    private boolean enableAlert;
    private double alertThreshold;

    public Budget() {
        this.monthlyBudget = 2000.00;
        this.includeIncome = false;
        this.enableAlert = true;
        this.alertThreshold = 80.0;
    }

    // Copy constructor
    public Budget(Budget other) {
        if (other == null) return;
        this.monthlyBudget = other.monthlyBudget;
        this.includeIncome = other.includeIncome;
        this.enableAlert = other.enableAlert;
        this.alertThreshold = other.alertThreshold;
    }

    // getter和setter
    public double getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(double budget) { this.monthlyBudget = budget; }
    public boolean isIncludeIncome() { return includeIncome; }
    public void setIncludeIncome(boolean include) { this.includeIncome = include; }
    public boolean isEnableAlert() { return enableAlert; }
    public void setEnableAlert(boolean enable) { this.enableAlert = enable; }
    public double getAlertThreshold() { return alertThreshold; }
    public void setAlertThreshold(double threshold) { this.alertThreshold = threshold; }

    public double calculateProgress(double currentSpending) {
        return monthlyBudget == 0 ? 0 : (currentSpending / monthlyBudget) * 100;
    }

    public boolean isOverBudget(double currentSpending) {
        return currentSpending > monthlyBudget;
    }

    // Return a defensive copy
    public Budget copy() { return new Budget(this); }
}