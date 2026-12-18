package com.example.accountmanager;

import com.example.accountmanager.model.dto.AccountDto;
import com.example.accountmanager.model.dto.HistoryDto;
import com.example.accountmanager.service.AccountService;
import com.example.accountmanager.service.HistoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

@WebServlet("/accounts/*")
public class AccountServlet extends HttpServlet {
    private final AccountService accountService = new AccountService();
    private final HistoryService historyService = new HistoryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            list(req, res);
        } else if (path.equals("/detail")) {
            detail(req, res);
        } else {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // POST /accounts                          body: name=...&balance=0
    // POST /accounts/{accountId}/histories    body: amount=1000&memo=...
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String[] seg = segments(req.getPathInfo());
        if (seg.length == 0) {
            create(req, res);
        } else if (seg.length == 2 && seg[1].equals("histories")) {
            Long accountId = parseLong(seg[0], res);
            if (accountId == null) return;
            createHistory(req, res, accountId);
        } else {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // PUT /accounts?id=1  body: name=...&balance=0
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        if (path != null && !path.equals("/")) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        update(req, res);
    }

    // DELETE /accounts?id=1
    // DELETE /accounts/{accountId}/histories/{historyId}
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String[] seg = segments(req.getPathInfo());
        if (seg.length == 0) {
            delete(req, res);
        } else if (seg.length == 3 && seg[1].equals("histories")) {
            Long accountId = parseLong(seg[0], res);
            if (accountId == null) return;
            Long historyId = parseLong(seg[2], res);
            if (historyId == null) return;
            deleteHistory(res, accountId, historyId);
        } else {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // "/1/histories/5" -> ["1", "histories", "5"], null 또는 "/" -> []
    private static String[] segments(String path) {
        return (path == null || path.equals("/")) ? new String[0] : path.substring(1).split("/");
    }

    private void list(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("accounts", accountService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/accounts.jsp").forward(req, res);
    }

    private void detail(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Long id = parseId(req, res);
        if (id == null) return;

        AccountDto account = accountService.findById(id);
        if (account == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("account", account);
        req.setAttribute("histories", historyService.findByAccountId(id));
        req.getRequestDispatcher("/WEB-INF/views/account-detail.jsp").forward(req, res);
    }

    private void create(HttpServletRequest req, HttpServletResponse res) throws IOException {
        AccountDto body = readBody(req, res);
        if (body == null) return;

        accountService.create(body);
        res.setStatus(HttpServletResponse.SC_CREATED);
    }

    private void update(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Long id = parseId(req, res);
        if (id == null) return;
        AccountDto body = readBody(req, res);
        if (body == null) return;

        int updated = accountService.update(new AccountDto(id, body.name(), body.balance()));
        if (updated == 0) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private void delete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Long id = parseId(req, res);
        if(id == null) return;

        int updated = accountService.delete(id);
        if(updated == 0) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private void createHistory(HttpServletRequest req, HttpServletResponse res, long accountId) throws IOException {
        AccountDto account = accountService.findById(accountId);
        if (account == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Map<String, String> form = readForm(req, res);
        if (form == null) return;

        long amount;
        try {
            amount = Long.parseLong(form.get("amount"));   // null이면 NumberFormatException
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "amount is required and must be a number");
            return;
        }

        String memo = form.get("memo");
        if (memo != null && memo.length() > 255) {        // 255 = history.memo VARCHAR(255)
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "memo max 255");
            return;
        }

        HistoryDto history = new HistoryDto(0, accountId, amount, memo, null);
        historyService.create(history);
        res.setStatus(HttpServletResponse.SC_CREATED);
    }

    private void deleteHistory(HttpServletResponse res, long accountId, long historyId) throws IOException {
        if (historyService.delete(accountId, historyId) == 0) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private AccountDto readBody(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Map<String, String> form = readForm(req, res);
        if (form == null) return null;

        String rawBalance = form.get("balance");
        long balance;
        try {
            balance = (rawBalance == null || rawBalance.isBlank()) ? 0 : Long.parseLong(rawBalance);   // 없으면 0
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "balance must be a number");
            return null;
        }

        String name = form.get("name");
        if (name == null || name.isBlank() || name.length() > 100 || balance < 0) {   // 100 = account.name VARCHAR(100)
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "name is required (max 100) and balance must be >= 0");
            return null;
        }
        return AccountDto.builder().name(name).balance(balance).build();
    }

    // "a=1&b=x%20y" -> {a=1, b=x y}. 잘못된 %인코딩이면 400 후 null
    private Map<String, String> readForm(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String body = new String(req.getInputStream().readAllBytes(), UTF_8);

        Map<String, String> form = new HashMap<>();
        try {
            for (String pair : body.split("&")) {
                int eq = pair.indexOf('=');
                if (eq < 0) continue;
                form.put(URLDecoder.decode(pair.substring(0, eq), UTF_8),
                        URLDecoder.decode(pair.substring(eq + 1), UTF_8));
            }
        } catch (IllegalArgumentException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "invalid body");
            return null;
        }
        return form;
    }

    private Long parseId(HttpServletRequest req, HttpServletResponse res) throws IOException {
        return parseLong(req.getParameter("id"), res);
    }

    private Long parseLong(String raw, HttpServletResponse res) throws IOException {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
    }
}
