<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.t2404e.playerevaluationsystem.entity.Player" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Danh Sách Người Chơi</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" />
    <style>
        body {
            background-color: #1a1a2e; /* Dark background */
            color: #f1f1f1; /* Light text */
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .container { max-width: 1000px; }
        .table {
            background-color: #2c2c54; /* Table background */
            color: #f1f1f1;
            border: 1px solid #4a4a8a;
        }
        .table thead th {
            color: #ffc107; /* Highlight headers */
            border-bottom: 2px solid #4a4a8a;
        }
        .table tbody tr:hover {
            background-color: #3f3f7a; /* Hover row */
        }
        .btn-action {
            width: 70px;
            margin: 2px;
        }
    </style>
</head>
<body>

<div class="container my-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="text-warning">Danh Sách Người Chơi</h2>
        <a href="<%= request.getContextPath() %>/player/create" class="btn btn-primary">
            <i class="fas fa-plus me-1"></i> Thêm Người Chơi Mới
        </a>
    </div>

    <table class="table table-hover align-middle">
        <thead>
        <tr>
            <th>ID</th>
            <th>Tên</th>
            <th>Tên Đầy Đủ</th>
            <th>Tuổi</th>
            <th class="text-center">Hành Động</th>
        </tr>
        </thead>
        <tbody>
        <% List<Player> playerList = (List<Player>) request.getAttribute("playerList"); %>
        <% if (playerList != null && !playerList.isEmpty()) { %>
        <% for (Player player : playerList) { %>
        <tr>
            <td><%= player.getPlayerId() %></td>
            <td><%= player.getName() %></td>
            <td><%= player.getFullName() %></td>
            <td><%= player.getAge() %></td>
            <td class="text-center">
                <%-- Nút Sửa (dẫn đến update servlet) --%>
                <a href="<%= request.getContextPath() %>/player/edit?id=<%= player.getPlayerId() %>" class="btn btn-sm btn-warning btn-action">
                    Sửa
                </a>
                <%-- Nút Xóa (dẫn đến delete servlet) --%>
                <button onclick="confirmDelete(<%= player.getPlayerId() %>, '<%= player.getName() %>')" class="btn btn-sm btn-danger btn-action">
                    Xóa
                </button>
            </td>
        </tr>
        <% } %>
        <% } else { %>
        <tr>
            <td colspan="5" class="text-center text-secondary">
                Chưa có người chơi nào được thêm vào hệ thống.
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
</div>

<%-- Form Xóa ẩn --%>
<form id="deleteForm" action="<%= request.getContextPath() %>/player/delete" method="POST" style="display: none;">
    <input type="hidden" name="playerId" id="deletePlayerId">
</form>

<script>
    function confirmDelete(id, name) {
        if (confirm(`Bạn có chắc chắn muốn xóa người chơi ${name} (ID: ${id}) không?`)) {
            document.getElementById('deletePlayerId').value = id;
            document.getElementById('deleteForm').submit();
        }
    }
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>