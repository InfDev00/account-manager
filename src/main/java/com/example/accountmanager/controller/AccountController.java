package com.example.accountmanager.controller;

import com.example.accountmanager.model.dto.AccountDto;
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
public class AccountController extends HttpServlet {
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

    // POST /accounts  body: name=...&balance=0
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        if (path != null && !path.equals("/")) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        create(req, res);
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

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        if(path != null && !path.equals("/")) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        delete(req, res);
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

    private AccountDto readBody(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String body = new String(req.getInputStream().readAllBytes(), UTF_8);

        Map<String, String> form = new HashMap<>();
        try {
            for (String pair : body.split("&")) {
                int eq = pair.indexOf('=');
                if (eq < 0) continue;
                form.put(URLDecoder.decode(pair.substring(0, eq), UTF_8),
                        URLDecoder.decode(pair.substring(eq + 1), UTF_8));
            }
        } catch (IllegalArgumentException e) {   // 잘못된 %인코딩
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "invalid body");
            return null;
        }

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
        return new AccountDto(0, name, balance);
    }

    private Long parseId(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            return Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
    }
}
