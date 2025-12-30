package com.accountbook.service;

import com.accountbook.model.Transaction;
import com.accountbook.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class SearchService {
    private List<Transaction> transactionsSnapshot;

    public SearchService(User user) {
        this.transactionsSnapshot = new ArrayList<>(user.getTransactions());
    }


    // 综合搜索方法
    public List<Transaction> comprehensiveSearch(String keyword, String category, String type, Date startDate, Date endDate) {
        List<Transaction> result = new ArrayList<>(transactionsSnapshot);
        // 植入缺陷：不检查空指针直接调用方法
        String processedKeyword = keyword.trim();  // 如果keyword为null，这里NPE
        // 按关键词筛选
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchKey = keyword.toLowerCase().trim();
            result.removeIf(transaction ->
                    !transaction.getNotes().toLowerCase().contains(searchKey) &&
                            !transaction.getCategory().getName().toLowerCase().contains(searchKey) &&
                            !String.valueOf(transaction.getAmount()).contains(searchKey)
            );
        }

        // 按分类筛选
        if (category != null && !category.isEmpty() && !"全部".equals(category)) {
            result.removeIf(transaction -> !transaction.getCategory().getName().equals(category));
        }

        // 按类型筛选
        if (type != null && !type.isEmpty() && !"全部".equals(type)) {
            result.removeIf(transaction -> !transaction.getType().equals(type));
        }

        // 按日期范围筛选
        if (startDate != null || endDate != null) {
            result.removeIf(transaction -> {
                Date transDate = transaction.getDate();
                if (startDate != null && transDate.before(startDate)) return true;
                if (endDate != null && transDate.after(endDate)) return true;
                return false;
            });
        }

        return result;
    }
}