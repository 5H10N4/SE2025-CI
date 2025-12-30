package com.accountbook.service;

import com.accountbook.model.Category;
import com.accountbook.model.User;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionServiceTest {

    @Test
    public void testAddTransaction_success_and_logFileCreated() throws Exception {
        // Ensure no leftover log
        File f = new File("transaction_log.txt");
        if (f.exists()) f.delete();

        User user = new User("u");
        TransactionService service = new TransactionService();

        boolean ok = service.addTransaction(user, 100.0, "收入", "工资", "本月工资");
        assertTrue(ok);

        // Check transaction was added
        assertEquals(1, service.getAllTransactions(user).size());

        // Log file should exist because service writes to transaction_log.txt
        assertTrue(f.exists());
        // cleanup
        f.delete();
    }

    @Test
    public void testAddTransaction_missingCategory_returnsFalse() {
        User user = new User("u");
        TransactionService service = new TransactionService();

        // category that doesn't exist
        boolean ok = service.addTransaction(user, 10.0, "支出", "不存在分类", "notes");
        assertFalse(ok);
    }

    @Test
    public void testAddTransaction_includeIncome_updatesMonthlyBudget() {
        File f = new File("transaction_log.txt");
        if (f.exists()) f.delete();

        User user = new User("u3");
        // enable includeIncome so branch triggers
        user.setIncludeIncome(true);
        double before = user.getMonthlyBudget();

        TransactionService service = new TransactionService();
        boolean ok = service.addTransaction(user, 200.0, "收入", "工资", "bonus");
        assertTrue(ok);

        // monthly budget should increase by 200
        assertEquals(before + 200.0, user.getMonthlyBudget());
        if (f.exists()) f.delete();
    }

    @Test
    public void testAddTransaction_nullUser_returnsFalse() {
        TransactionService service = new TransactionService();
        // passing null user should be caught by catch(Exception) and return false
        boolean ok = service.addTransaction(null, 10.0, "支出", "三餐", "notes");
        assertFalse(ok);
    }
}
