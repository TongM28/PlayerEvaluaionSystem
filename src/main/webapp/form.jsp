<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.t2404e.playerevaluationsystem.entity.Player" %>
<%@ page import="com.t2404e.playerevaluationsystem.entity.PlayerIndex" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản Lý Người Chơi</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #1a1a2e;
            color: #f1f1f1;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .form-container {
            max-width: 700px;
            margin: 40px auto;
            background: #2c2c54;
            padding: 30px;
            border-radius: 12px;
            box-shadow: 0 0 20px rgba(0,0,0,0.3);
            border: 1px solid #4a4a8a;
        }
        .form-label { color: #b0b0b0; }
        .form-control {
            background-color: #3f3f7a !important;
            color: #f1f1f1 !important;
            border: 1px solid #4a4a8a !important;
            color-scheme: dark;
        }
        .form-control:focus {
            border-color: #8a8aff !important;
            box-shadow: 0 0 0 0.25rem rgba(138, 138, 255, 0.25) !important;
        }
        .index-group {
            border: 1px solid #4a4a8a;
            padding: 15px;
            border-radius: 8px;
            background-color: #3f3f7a;
        }
    </style>
</head>
<body>

<div class="form-container">
    <%
        String action = (String) request.getAttribute("action");
        Player player = (Player) request.getAttribute("player");
        List<PlayerIndex> indexers = (List<PlayerIndex>) request.getAttribute("indexers");
    %>

    <h3 class="text-primary mb-4">
        <%= "update".equals(action) ? "Cập Nhật Người Chơi" : "Thêm Người Chơi Mới" %>
    </h3>

    <%-- Xử lý thông báo lỗi (VALIDATE) --%>
    <% List<String> errors = (List<String>) request.getAttribute("errors"); %>
    <% if (errors != null && !errors.isEmpty()) { %>
    <div class="alert alert-danger" role="alert">
        <ul class="mb-0">
            <% for (String error : errors) { %>
            <li><%= error %></li>
            <% } %>
        </ul>
    </div>
    <% } %>

    <form action="<%= request.getContextPath() %>/player/<%= "update".equals(action) ? "edit" : "create" %>" method="POST">
        <input type="hidden" name="action" value="<%= action %>">

        <%-- FIELD ID cho UPDATE --%>
        <% if ("update".equals(action) && player.getPlayerId() != null) { %>
        <input type="hidden" name="playerId" value="<%= player.getPlayerId() %>">
        <div class="mb-3 text-secondary">ID Người Chơi: <%= player.getPlayerId() %></div>
        <% } %>

        <div class="row mb-3">
            <div class="col-md-6">
                <label for="name" class="form-label">Tên Ngắn (Name)</label>
                <input type="text" class="form-control" id="name" name="name"
                       value="<%= player != null && player.getName() != null ? player.getName() : "" %>" required>
            </div>
            <div class="col-md-6">
                <label for="fullName" class="form-label">Tên Đầy Đủ</label>
                <input type="text" class="form-control" id="fullName" name="fullName"
                       value="<%= player != null && player.getFullName() != null ? player.getFullName() : "" %>" required>
            </div>
        </div>

        <div class="mb-4">
            <label for="age" class="form-label">Tuổi</label>
            <input type="text" class="form-control" id="age" name="age"
                   value="<%= player != null && player.getAge() != null ? player.getAge() : "" %>" required>
        </div>

        <h4 class="text-light mb-3">Chỉ Số Đánh Giá</h4>
        <div class="row index-group">
            <% if (indexers != null) { %>
            <% for (PlayerIndex indexer : indexers) { %>
            <div class="col-md-4 mb-3">
                <label for="<%= indexer.getIndexName() %>" class="form-label text-warning-light small">
                    <%= indexer.getIndexName().toUpperCase() %> (min: <%= String.format("%.2f", indexer.getValueMin()) %>, max: <%= String.format("%.2f", indexer.getValueMax()) %>)
                </label>
                <%-- Hiển thị giá trị cũ nếu có (cho cả Edit và lỗi Validate) --%>
                <input type="number" step="any" class="form-control"
                       id="<%= indexer.getIndexName() %>"
                       name="<%= indexer.getIndexName() %>"
                       value="<%= indexer.getValue() != null ? String.format("%.2f", indexer.getValue()) : "" %>"
                       required>
            </div>
            <% } %>
            <% } else { %>
            <div class="col-12 text-center text-danger">Không tải được khung chỉ số (Indexer) từ Database.</div>
            <% } %>
        </div>

        <div class="d-flex justify-content-end mt-4">
            <button type="submit" class="btn btn-success btn-lg me-2">
                <%= "update".equals(action) ? "Lưu Thay Đổi" : "Lưu Người Chơi" %>
            </button>
            <a href="<%= request.getContextPath() %>/player/list" class="btn btn-secondary btn-lg">Hủy</a>
        </div>
    </form>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>