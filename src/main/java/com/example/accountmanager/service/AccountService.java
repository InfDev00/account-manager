package com.example.accountmanager.service;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.AccountDto;
import com.example.accountmanager.model.repository.AccountRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountService {

    private final AccountRepository repository = new AccountRepository();

    public List<AccountDto> findAll() {
        Connection conn = JDBCTemplateUtil.getConnection();
        try {
            return repository.findAll(conn);
        } catch (SQLException e) {
            throw new RuntimeException("fail to find all", e);
        } finally {
            JDBCTemplateUtil.close(conn);
        }
    }

    public AccountDto findById(long id) {
        Connection conn = JDBCTemplateUtil.getConnection();
        try {
            return repository.findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("fail to find by id", e);
        } finally {
            JDBCTemplateUtil.close(conn);
        }
    }
}
