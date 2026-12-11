package com.example.accountmanager.model.repository;

import com.example.accountmanager.model.dto.AccountDto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static com.example.accountmanager.common.JDBCTemplateUtil.close;

public class AccountRepository {

    private AccountDto toDto(ResultSet rst) throws SQLException {
        return new AccountDto(rst.getLong("id"),
                rst.getString("name"),
                rst.getLong("balance"));
    }

    public List<AccountDto> findAll(Connection conn) throws SQLException {
        List<AccountDto> list = new ArrayList<>();
        PreparedStatement pst = null;
        ResultSet rst = null;

        try {
            pst = conn.prepareStatement("SELECT * FROM account ORDER BY id");
            rst = pst.executeQuery();
            while (rst.next()) {
                AccountDto dto = toDto(rst);
                list.add(dto);
            }
        } finally {
            close(rst);
            close(pst);
        }
        return list;
    }

    public AccountDto findById(Connection conn, long id) throws SQLException {
        AccountDto dto = null;
        PreparedStatement pst = null;
        ResultSet rst = null;

        try {
            pst = conn.prepareStatement("SELECT * FROM account WHERE id = ?");
            pst.setLong(1, id);
            rst = pst.executeQuery();
            if (rst.next()) {
                dto = toDto(rst);
            }
        } finally {
            close(rst);
            close(pst);
        }
        return dto;
    }
}
