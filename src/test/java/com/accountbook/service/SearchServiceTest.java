package com.accountbook.service;

import com.accountbook.model.Category;
import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchServiceTest {

    @Test
    public void testComprehensiveSearch_allFilters() {
        User user = new User("u");
        Category cat = new Category("测试分类", "支出");
        // add category into user's list by modifying returned reference (User#getCategories returns internal list)
        user.getCategories().add(cat);

        user.addTransaction(50.0, "支出", cat, "午餐 支出 测试");
        user.addTransaction(120.0, "收入", new Category("工资", "收入"), "工资 收入");

        SearchService service = new SearchService(user);

        // keyword match notes
        List<Transaction> res1 = service.comprehensiveSearch("午餐", "全部", "全部", null, null);
        assertEquals(1, res1.size());

        // category filter
        List<Transaction> res2 = service.comprehensiveSearch("", "测试分类", "全部", null, null);
        assertEquals(1, res2.size());

        // type filter
        List<Transaction> res3 = service.comprehensiveSearch("", "全部", "收入", null, null);
        assertEquals(1, res3.size());

        // date range filter - future start date excludes transactions
        Date future = new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24);
        List<Transaction> res4 = service.comprehensiveSearch("", "全部", "全部", future, null);
        assertEquals(0, res4.size());
    }

    @Test
    public void testComprehensiveSearch_nullKeyword_causesNPEHandledByTest() {
        User user = new User("u2");
        SearchService service = new SearchService(user);
        // The SearchService has a line that does keyword.trim() without null check, which will NPE
        // We assert that passing null will throw NullPointerException
        assertThrows(NullPointerException.class, () -> service.comprehensiveSearch(null, "全部", "全部", null, null));
    }
}

