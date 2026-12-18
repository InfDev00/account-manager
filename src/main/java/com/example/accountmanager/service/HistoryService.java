package com.example.accountmanager.service;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.AccountDto;
import com.example.accountmanager.model.dto.HistoryDto;
import com.example.accountmanager.model.repository.AccountRepository;
import com.example.accountmanager.model.repository.HistoryRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class HistoryService {

    private final HistoryRepository historyRepository = new HistoryRepository();
    private final AccountRepository accountRepository = new AccountRepository();

    public List<HistoryDto> findAll() {
        return mapper(historyRepository::findAll, "fail to find all");
    }

    public List<HistoryDto> findByAccountId(long accountId) {
        return mapper(c -> historyRepository.findByAccountId(c, accountId), "fail to find by " + accountId);
    }

    public Integer create(HistoryDto historyDto) {
        return mapper(c -> {
            return historyRepository.createHistory(c, historyDto);
        }, "fail to create");
    }

    public Integer delete(long accountId, long id) {
        return mapper(c -> historyRepository.delete(c, accountId, id), "fail to delete");
    }

    // 학습을 위해서 일부러 일일이 작성함
    @FunctionalInterface
    private interface SqlThrowFunction<T, R, E extends SQLException> {
        R apply(T t) throws E;
    }
    private <T> T mapper (SqlThrowFunction<Connection, T, SQLException> function, String error) {
        Connection conn = JDBCTemplateUtil.getConnection();
        try {
            T result = function.apply(conn);
            conn.commit();
            return result;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException re) {
                e.addSuppressed(re);
            }
            throw new RuntimeException(error, e);
        } finally {
            JDBCTemplateUtil.close(conn);
        }
    }
}
