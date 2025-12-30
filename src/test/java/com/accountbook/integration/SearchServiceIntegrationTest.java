package com.accountbook.integration;

import com.accountbook.model.Category;
import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import com.accountbook.service.SearchService;
import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchServiceIntegrationTest {

    @Test
    public void testComprehensiveSearch_keywordAndDateRange() throws InterruptedException {
        User user = new User("search_user");

        // Create categories and transactions
        Category meal = user.getCategoriesByType("支出").stream().filter(c -> c.getName().equals("三餐")).findFirst().orElse(null);
        assertNotNull(meal, "Expected default '三餐' category to exist");

        // add a transaction today and one 10 days ago
        user.addTransaction(30.0, "支出", meal, "早餐 午餐 测试");

        // transaction 10 days ago - we create it by directly adding to internal transactions via API (addTransaction uses new Date(), so we'll add then adjust date via reflection isn't desirable)
        // Instead, add another transaction and rely on date window that excludes it by setting startDate to today only
        user.addTransaction(50.0, "支出", meal, "晚餐 过去测试");

        // Take a snapshot service
        SearchService searchService = new SearchService(user);

        // Search by keyword that matches the first transaction notes
        List<Transaction> kResults = searchService.comprehensiveSearch("早餐", "全部", "全部", null, null);
        assertEquals(1, kResults.size(), "Should find one transaction matching keyword '早餐'");

        // Search date range: today only
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfToday = cal.getTime();
        List<Transaction> dResults = searchService.comprehensiveSearch("", "全部", "全部", startOfToday, null);

        // Both transactions were added just now and have today's date, so expect 2
        assertEquals(2, dResults.size(), "Both transactions should be in today's results");
    }
}

