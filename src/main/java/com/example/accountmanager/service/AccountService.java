package com.example.accountmanager.service;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.AccountDto;
import com.example.accountmanager.model.repository.AccountRepository;
import com.example.accountmanager.model.repository.HistoryRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountService {
    private final AccountRepository repository = new AccountRepository();
    private final HistoryRepository historyRepository = new HistoryRepository();

    public List<AccountDto> findAll() {
        return mapper(repository::findAll, "fail to find all");
    }

    public AccountDto findById(long id) {
        return mapper(c -> repository.findById(c, id), "fail to find" + id);
    }

    public Integer create(AccountDto dto) {
        return mapper(c -> repository.createAccount(c, dto), "fail to create");
    }

    public Integer update(AccountDto dto) {
        return mapper(c -> repository.updateAccount(c, dto), "fail to update");
    }

    // 하나의 connection끼리 트랜잭션으로 처리. autocommit이 꺼져 있으므로
    public Integer delete(long id) {
        return mapper(c -> {
            historyRepository.deleteByAccountId(c, id);
            return repository.deleteAccount(c, id);
        }, "fail to delete " + id);
    }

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
