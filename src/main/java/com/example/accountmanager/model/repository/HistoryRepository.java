package com.example.accountmanager.model.repository;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.HistoryDto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistoryRepository {

    private HistoryDto toDto(ResultSet rst) throws SQLException {
        return new HistoryDto(rst.getLong("id"),
                rst.getLong("account_id"),
                rst.getLong("amount"),
                rst.getString("memo"),
                rst.getObject("created_at", LocalDateTime.class));
    }

    public List<HistoryDto> findAll(Connection conn) throws SQLException {
        List<HistoryDto> list = new ArrayList<>();
        PreparedStatement pst = null;
        ResultSet rst = null;

        try {
            pst = conn.prepareStatement("SELECT * FROM history ORDER BY id");
            rst = pst.executeQuery();
            while(rst.next()) {
                list.add(toDto(rst));
            }
        } finally {
            JDBCTemplateUtil.close(rst);
            JDBCTemplateUtil.close(pst);
        }
        return list;
    }

    public List<HistoryDto> findByAccountId(Connection conn, long accountId) throws SQLException {
        List<HistoryDto> list = new ArrayList<>();
        PreparedStatement pst = null;
        ResultSet rst = null;

        try {
            pst = conn.prepareStatement("SELECT * FROM history WHERE account_id = ? ORDER BY id");
            pst.setLong(1 ,accountId);
            rst = pst.executeQuery();
            while(rst.next()) {
                list.add(toDto(rst));
            }
        } finally {
            JDBCTemplateUtil.close(rst);
            JDBCTemplateUtil.close(pst);
        }
        return list;
    }

    public int deleteByAccountId(Connection conn, long accountId) throws SQLException {
        PreparedStatement pst = null;
        try {
            pst = conn.prepareStatement("DELETE FROM history WHERE account_id = ?");
            pst.setLong(1, accountId);
            return pst.executeUpdate();
        } finally {
            JDBCTemplateUtil.close(pst);
        }
    }

    public int createHistory(Connection conn, HistoryDto dto) throws SQLException {
        PreparedStatement pst = null;
        try {
            pst = conn.prepareStatement("""
                    INSERT INTO history (account_id, amount, memo) VALUES (?,?,?)
                    """);
            pst.setLong(1, dto.accountId());
            pst.setLong(2, dto.amount());
            pst.setString(3, dto.memo());
            return pst.executeUpdate();
        } finally {
            JDBCTemplateUtil.close(pst);
        }
    }

    // account_id도 조건에 넣어 다른 계좌의 내역을 지우지 못하게 한다
    public int delete(Connection conn, long accountId, long id) throws SQLException {
        PreparedStatement pst = null;
        try {
            pst = conn.prepareStatement("DELETE FROM history WHERE id = ? AND account_id = ?");
            pst.setLong(1, id);
            pst.setLong(2, accountId);
            return pst.executeUpdate();
        } finally {
            JDBCTemplateUtil.close(pst);
        }
    }
}
