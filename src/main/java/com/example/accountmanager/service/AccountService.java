package com.example.accountmanager.service;

import com.example.accountmanager.common.JDBCTemplateUtil;
import com.example.accountmanager.model.dto.AccountDto;
import com.example.accountmanager.model.repository.AccountRepository;
import com.example.accountmanager.model.repository.HistoryRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Function;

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

    /**
     * 결제 내역 → 계좌 순서로 지운다 (history 가 FK 로 account 를 참조하므로 순서가 중요).
     * 같은 Connection = 한 트랜잭션이라, 계좌 삭제가 실패하면 내역 삭제도 롤백된다.
     */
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
            conn.commit();   // autoCommit=false 이므로 커밋하지 않으면 close 시 롤백됨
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
