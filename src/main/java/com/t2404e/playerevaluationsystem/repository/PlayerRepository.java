package com.t2404e.playerevaluationsystem.repository;

import com.t2404e.playerevaluationsystem.entity.Player;
import com.t2404e.playerevaluationsystem.entity.PlayerIndex;
import com.t2404e.playerevaluationsystem.util.DBUtil;

import java.sql.Connection; // THÊM: Thiếu import Connection
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlayerRepository {

    /**
     * Lấy tất cả Indexer (khung chỉ số: name, min, max) từ bảng indexer.
     * Dùng để xây dựng form Thêm/Sửa.
     */
    public List<PlayerIndex> findAllIndexers() { // SỬA: Lỗi cú pháp piblic -> public
        String sql = "SELECT index_id, name, valueMin, valueMax FROM indexer";
        List<PlayerIndex> indexes = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                PlayerIndex pi = new PlayerIndex();
                pi.setIndexId(rs.getInt("index_id"));
                pi.setIndexName(rs.getString("name"));
                // SỬA LỖI: Cần dùng setter (setValueMin) thay vì getter (getValueMin)
                pi.setValueMin(rs.getFloat("valueMin"));
                pi.setValueMax(rs.getFloat("valueMax"));
                indexes.add(pi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return indexes;
    }

    /**
     * Lấy tất cả giá trị chỉ số (value) của một Player cụ thể.
     * Phương thức này sử dụng JOIN.
     */
    // SỬA: Đổi tên phương thức thành findPlayerIndices và sửa tham số player_id
    public List<PlayerIndex> findPlayerIndices(int playerId) {
        String sql = "SELECT pi.id, pi.value, i.index_id, i.name, i.valueMin, i.valueMax " +
                "FROM player_index pi " +
                "INNER JOIN indexer i ON pi.index_id = i.index_id " +
                "WHERE pi.player_id = ?";

        List<PlayerIndex> indices = new ArrayList<>(); // SỬA: Đổi tên biến list thành indices
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PlayerIndex pi = new PlayerIndex();
                    pi.setId(rs.getInt("id"));
                    pi.setPlayerId(playerId);
                    pi.setIndexId(rs.getInt("index_id"));
                    pi.setValue(rs.getFloat("value"));

                    // Ánh xạ thông tin JOIN
                    pi.setIndexName(rs.getString("name"));
                    pi.setValueMin(rs.getFloat("valueMin"));
                    pi.setValueMax(rs.getFloat("valueMax"));

                    indices.add(pi); // THÊM: Thiếu lệnh thêm vào list
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return indices; // SỬA: Trả về indices
    }

    /**
     * Thêm Player mới và các chỉ số của họ (sử dụng Transaction).
     */
    public void save(Player player) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection(); // SỬA LỖI: DBtil -> DBUtil
            conn.setAutoCommit(false);

            // 1. INSERT vào bảng player
            String sqlPlayer = "INSERT INTO player (name, full_name, age, index_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement psPlayer = conn.prepareStatement(sqlPlayer, Statement.RETURN_GENERATED_KEYS)) {
                psPlayer.setString(1, player.getName());
                psPlayer.setString(2, player.getFullName());
                psPlayer.setString(3, player.getAge());
                psPlayer.setInt(4, player.getIndexId());
                psPlayer.executeUpdate();

                int playerId = -1;
                try (ResultSet rs = psPlayer.getGeneratedKeys()) {
                    if (rs.next()) {
                        playerId = rs.getInt(1);
                    }
                }

                // 2. INSERT vào bảng player_index
                // SỬA LỖI LOGIC: Chỉ insert nếu playerId thành công AND player.getIndices() tồn tại
                if (playerId != -1 && player.getIndices() != null) {
                    // SỬA LỖI: sqlIndexer -> sqlIndex và sử dụng tên biến PreparedStatement đúng
                    String sqlIndex = "INSERT INTO player_index (player_id, index_id, value) VALUES (?, ?, ?)";
                    try (PreparedStatement psIndex = conn.prepareStatement(sqlIndex)) {
                        for (PlayerIndex pi : player.getIndices()) {
                            // SỬA LỖI LOGIC: Phải dùng playerId vừa được tạo, KHÔNG dùng pi.getPlayerId()
                            psIndex.setInt(1, playerId);
                            psIndex.setInt(2, pi.getIndexId());
                            psIndex.setFloat(3, pi.getValue());
                            psIndex.addBatch();
                        }
                        psIndex.executeBatch();
                    }
                }
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            e.printStackTrace();
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    // Get List Player simple (use for ListPage)
    public List<Player> findAll() {
        String sql = "SELECT player_id, name, full_name, age, index_id FROM player ORDER BY player_id DESC";
        List<Player> playerList = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Player player = new Player(
                        rs.getInt("player_id"),
                        rs.getString("name"),
                        rs.getString("full_name"),
                        rs.getString("age"),
                        rs.getInt("index_id")
                );
                // CHỈ LẤY THÔNG TIN CƠ BẢN (KHÔNG LOAD CHỈ SỐ Ở ĐÂY)
                playerList.add(player);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return playerList;
    }

    /**
     * Lấy thông tin chi tiết Player (bao gồm cả chỉ số).
     */
    public Player findById(int id) {
        String sql = "SELECT player_id, name, full_name, age, index_id FROM player WHERE player_id = ?";
        Player player = null;
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    player = new Player(
                            rs.getInt("player_id"),
                            rs.getString("name"),
                            rs.getString("full_name"),
                            rs.getString("age"),
                            rs.getInt("index_id")
                    );
                    // BƯỚC QUAN TRỌNG: Load chỉ số bằng helper method (JOIN đã được thực hiện bên trong)
                    List<PlayerIndex> indices = findPlayerIndices(id);
                    player.setIndices(indices);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return player;
    }

    /**
     * Cập nhật thông tin Player và các chỉ số (sử dụng Transaction).
     */
    public void update(Player player) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. UPDATE bảng player
            String sqlPlayer = "UPDATE player SET name=?, full_name=?, age=?, index_id=? WHERE player_id=?";
            try (PreparedStatement psPlayer = conn.prepareStatement(sqlPlayer)) {
                psPlayer.setString(1, player.getName());
                psPlayer.setString(2, player.getFullName());
                psPlayer.setString(3, player.getAge());
                psPlayer.setInt(4, player.getIndexId());
                psPlayer.setInt(5, player.getPlayerId());
                psPlayer.executeUpdate();
            }

            // 2. UPDATE bảng player_index (Cập nhật giá trị chỉ số)
            if (player.getIndices() != null) {
                // UPDATE player_index dựa trên player_id và index_id
                String sqlIndex = "UPDATE player_index SET value=? WHERE player_id=? AND index_id=?";
                try (PreparedStatement psIndex = conn.prepareStatement(sqlIndex)) {
                    for (PlayerIndex pi : player.getIndices()) {
                        psIndex.setFloat(1, pi.getValue());
                        psIndex.setInt(2, player.getPlayerId());
                        psIndex.setInt(3, pi.getIndexId());
                        psIndex.addBatch();
                    }
                    psIndex.executeBatch();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            e.printStackTrace();
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * Xóa Player và các chỉ số liên quan (sử dụng Transaction).
     */
    public void delete(int playerId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Xóa các chỉ số trong player_index (Phải xóa trước do khóa ngoại)
            String sqlIndex = "DELETE FROM player_index WHERE player_id = ?";
            try (PreparedStatement psIndex = conn.prepareStatement(sqlIndex)) {
                psIndex.setInt(1, playerId);
                psIndex.executeUpdate();
            }

            // 2. Xóa Player trong bảng player
            String sqlPlayer = "DELETE FROM player WHERE player_id = ?";
            try (PreparedStatement psPlayer = conn.prepareStatement(sqlPlayer)) {
                psPlayer.setInt(1, playerId);
                psPlayer.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            e.printStackTrace();
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}