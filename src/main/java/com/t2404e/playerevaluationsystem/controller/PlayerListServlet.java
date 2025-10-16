package com.t2404e.playerevaluationsystem.controller;

import com.t2404e.playerevaluationsystem.entity.Player;
import com.t2404e.playerevaluationsystem.repository.PlayerRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "PlayerListServlet", urlPatterns = "/player/list")
public class PlayerListServlet extends HttpServlet {
    private final PlayerRepository playerRepository = new PlayerRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. Lấy danh sách người chơi từ Repository
        List<Player> playerList = playerRepository.findAll();

        // 2. Đặt danh sách vào request attribute
        req.setAttribute("playerList", playerList);

        // 3. Chuyển tiếp đến trang JSP
        req.getRequestDispatcher("/list.jsp").forward(req, resp);
    }
}