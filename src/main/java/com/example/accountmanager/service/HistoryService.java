package com.example.accountmanager.service;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.HistoryDto;
import com.example.accountmanager.model.repository.HistoryRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class HistoryService {

    private final HistoryRepository repository = new HistoryRepository();

    public List<HistoryDto> findAll() {
        Connection conn = JDBCTemplateUtil.getConnection();

        try {
            return repository.findAll(conn);
        } catch (SQLException e) {
            throw new RuntimeException("fail to find all", e);
        } finally {
            JDBCTemplateUtil.close(conn);
        }
    }

    public List<HistoryDto> findByAccountId(long accountId) {
        Connection conn = JDBCTemplateUtil.getConnection();

        try {
            return repository.findByAccountId(conn, accountId);
        } catch (SQLException e) {
            throw new RuntimeException("fail to find by account id", e);
        } finally {
            JDBCTemplateUtil.close(conn);
        }
    }
}
