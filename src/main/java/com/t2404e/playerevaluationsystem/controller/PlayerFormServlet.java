package com.t2404e.playerevaluationsystem.controller;

import com.t2404e.playerevaluationsystem.entity.Player;
import com.t2404e.playerevaluationsystem.entity.PlayerIndex;
import com.t2404e.playerevaluationsystem.repository.PlayerRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "PlayerFormServlet", urlPatterns = {"/player/create", "/player/edit"})
public class PlayerFormServlet extends HttpServlet {
    private final PlayerRepository playerRepository = new PlayerRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        // Luồng 1: THÊM MỚI (/player/create)
        if ("/player/create".equals(path)) {
            List<PlayerIndex> indexers = playerRepository.findAllIndexers();
            req.setAttribute("indexers", indexers);
            req.setAttribute("action", "create");
            req.setAttribute("player", new Player()); // Đảm bảo đối tượng player tồn tại
            req.getRequestDispatcher("/form.jsp").forward(req, resp);
        }

        // Luồng 2: SỬA (/player/edit)
        else if ("/player/edit".equals(path)) {
            String idParam = req.getParameter("id");
            int playerId;

            try {
                playerId = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID người chơi không hợp lệ.");
                return;
            }

            // 1. Tìm Player và chỉ số (Check tồn tại)
            Player playerToEdit = playerRepository.findById(playerId);

            if (playerToEdit == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy người chơi có ID: " + playerId);
                return;
            }

            // 2. Lấy khung chỉ số (Indexer) và ghép giá trị cũ vào
            List<PlayerIndex> indexers = playerRepository.findAllIndexers();

            for (PlayerIndex indexer : indexers) {
                for (PlayerIndex existingIndex : playerToEdit.getIndices()) {
                    if (indexer.getIndexId().equals(existingIndex.getIndexId())) {
                        indexer.setValue(existingIndex.getValue());
                        break;
                    }
                }
            }

            req.setAttribute("player", playerToEdit);
            req.setAttribute("indexers", indexers);
            req.setAttribute("action", "update");
            req.getRequestDispatcher("/form.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String name = req.getParameter("name");
        String fullName = req.getParameter("fullName");
        String age = req.getParameter("age");
        String action = req.getParameter("action");
        String playerIdParam = req.getParameter("playerId"); // Chỉ tồn tại khi update

        // Lấy khung chỉ số (Indexer) để biết cần lấy tham số nào và Validate
        List<PlayerIndex> indexers = playerRepository.findAllIndexers();
        List<PlayerIndex> playerIndices = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // Validate cơ bản
        if (name == null || name.trim().isEmpty()) { errors.add("Tên ngắn không được để trống."); }
        if (fullName == null || fullName.trim().isEmpty()) { errors.add("Tên đầy đủ không được để trống."); }
        if (age == null || age.trim().isEmpty()) { errors.add("Tuổi không được để trống."); }

        // Validate và thu thập chỉ số
        for (PlayerIndex indexer : indexers) {
            String paramName = indexer.getIndexName();
            String paramValueStr = req.getParameter(paramName);

            try {
                float value = Float.parseFloat(paramValueStr);

                // VALIDATE DỮ LIỆU (Kiểm tra min/max)
                if (value < indexer.getValueMin() || value > indexer.getValueMax()) {
                    errors.add(String.format("Chỉ số '%s' phải nằm trong khoảng %.2f đến %.2f.",
                            paramName.toUpperCase(), indexer.getValueMin(), indexer.getValueMax()));
                }

                // Nếu hợp lệ, tạo đối tượng PlayerIndex để lưu
                PlayerIndex pi = new PlayerIndex();
                pi.setIndexId(indexer.getIndexId());
                pi.setValue(value);
                playerIndices.add(pi);

            } catch (NumberFormatException e) {
                errors.add(String.format("Chỉ số '%s' không phải là số hợp lệ.", paramName.toUpperCase()));
            }

            // Lưu giá trị đã nhập vào indexers để hiển thị lại nếu có lỗi
            indexer.setValue(getSubmittedIndexValue(req, paramName));
        }

        // Nếu có lỗi, gửi lỗi và dữ liệu đã nhập lại form
        if (!errors.isEmpty()) {
            Player playerToReturn = new Player(null, name, fullName, age, 1);
            if ("update".equals(action)) {
                try {
                    playerToReturn.setPlayerId(Integer.parseInt(playerIdParam));
                } catch (NumberFormatException ignored) {}
            }

            req.setAttribute("errors", errors);
            req.setAttribute("player", playerToReturn);
            req.setAttribute("indexers", indexers);
            req.setAttribute("action", action);
            req.getRequestDispatcher("/form.jsp").forward(req, resp);
            return;
        }

        // --- Xử lý Lưu Database ---
        Player player = new Player();
        if ("update".equals(action)) {
            player.setPlayerId(Integer.parseInt(playerIdParam));
        }
        player.setName(name);
        player.setFullName(fullName);
        player.setAge(age);
        player.setIndexId(1);
        player.setIndices(playerIndices);

        try {
            if ("create".equals(action)) {
                playerRepository.save(player);
            } else if ("update".equals(action)) {
                playerRepository.update(player);
            }
            resp.sendRedirect(req.getContextPath() + "/player/list");

        } catch (SQLException e) {
            // Xử lý lỗi SQL
            errors.add("Lỗi Database: Không thể thực hiện thao tác. Vui lòng kiểm tra log.");
            req.setAttribute("errors", errors);
            req.setAttribute("player", player);
            req.setAttribute("indexers", indexers);
            req.getRequestDispatcher("/form.jsp").forward(req, resp);
        }
    }

    // Helper function để lấy giá trị đã submit cho việc hiển thị lại
    private Float getSubmittedIndexValue(HttpServletRequest req, String indexName) {
        String val = req.getParameter(indexName);
        if (val == null || val.trim().isEmpty()) return null;
        try {
            return Float.parseFloat(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}