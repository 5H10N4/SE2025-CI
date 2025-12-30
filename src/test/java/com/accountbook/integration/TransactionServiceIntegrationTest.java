package com.accountbook.integration;

import com.accountbook.model.Category;
import com.accountbook.model.User;
import com.accountbook.service.TransactionService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionServiceIntegrationTest {

    @Test
    public void testAddIncomeUpdatesBudgetAndCreatesTransaction() {
        User user = new User("integration_user");

        // Prepare budget and enable including income into budget
        user.setMonthlyBudget(1000.0);
        user.setIncludeIncome(true);

        TransactionService txService = new TransactionService();

        // Ensure the income category exists by default
        List<Category> incomeCategories = user.getCategoriesByType("收入");
        assertFalse(incomeCategories.isEmpty(), "Expected at least one income category");
        String incomeCategoryName = incomeCategories.get(0).getName();

        boolean ok = txService.addTransaction(user, 200.0, "收入", incomeCategoryName, "测试工资");

        assertTrue(ok, "addTransaction should return true for existing category");
        assertEquals(1, user.getTransactions().size(), "There should be one transaction recorded");

        // Budget should be increased by the income amount because includeIncome was enabled
        assertEquals(1200.0, user.getMonthlyBudget(), 0.001);
    }
}

