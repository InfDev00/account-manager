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

@WebServlet("/accounts/*")
public class AccountController extends HttpServlet {
    private final AccountService accountService = new AccountService();
    private final HistoryService historyService = new HistoryService();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo();

        if(path == null || path.equals("/")) {
            list(req, res);
        } else if(path.equals("/detail")) {
            detail(req, res);
        } else {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("accounts", accountService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/accounts.jsp").forward(req, res);
    }
    
    private void detail(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        AccountDto account = accountService.findById(id);
        if(account == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("account", account);
        req.setAttribute("histories", historyService.findByAccountId(id));
        req.getRequestDispatcher("/WEB-INF/views/account-detail.jsp").forward(req, res);
    }
}
