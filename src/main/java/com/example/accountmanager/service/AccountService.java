package com.example.accountmanager.service;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.AccountDto;
import com.example.accountmanager.model.repository.AccountRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Function;

public class AccountService {
    private final AccountRepository repository = new AccountRepository();

    public List<AccountDto> findAll() {
        return mapper(repository::findAll, "fail to find all");
    }

    public AccountDto findById(long id) {
        return mapper(c -> repository.findById(c, id), "fail to find" + id);
    }

    public Integer create(AccountDto dto) {
        return mapper(c -> repository.createAccount(c, dto), "fail to create");
    }

    @FunctionalInterface
    private interface SqlThrowFunction<T, R, E extends SQLException> {
        R apply(T t) throws E;
    }

    private <T> T mapper (SqlThrowFunction<Connection, T, SQLException> function, String error) {
        Connection conn = JDBCTemplateUtil.getConnection();
        try {
            return function.apply(conn);
        } catch (SQLException e) {
            throw new RuntimeException(error, e);
        } finally {
            JDBCTemplateUtil.close(conn);
        }
    }
}
