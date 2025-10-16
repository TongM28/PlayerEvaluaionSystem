package com.t2404e.playerevaluationsystem.controller;

import com.t2404e.playerevaluationsystem.repository.PlayerRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "PlayerDeleteServlet", urlPatterns = "/player/delete")
public class PlayerDeleteServlet extends HttpServlet {
    private final PlayerRepository playerRepository = new PlayerRepository();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String playerIdParam = req.getParameter("playerId");

        try {
            int playerId = Integer.parseInt(playerIdParam);

            // Gọi phương thức delete trong Repository
            playerRepository.delete(playerId);

            // Xóa thành công, chuyển hướng về trang danh sách
            resp.sendRedirect(req.getContextPath() + "/player/list");

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID người chơi không hợp lệ.");
        } catch (SQLException e) {
            // Xử lý lỗi khi xóa trong DB (ví dụ: lỗi khóa ngoại hoặc kết nối)
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể xóa người chơi do lỗi hệ thống.");
        }
    }
}