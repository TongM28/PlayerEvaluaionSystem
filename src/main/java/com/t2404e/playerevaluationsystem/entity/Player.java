package com.t2404e.playerevaluationsystem.entity;

import java.util.List;

public class Player {
    private Integer playerId;
    private String name; // Tên ngắn (ví dụ: Beckham)
    private String fullName;
    private String age;
    private Integer indexId; // Theo thiết kế DB gốc

    // Danh sách các chỉ số cụ thể của người chơi này (Dùng khi đọc/hiển thị)
    private List<PlayerIndex> indices;

    // Constructors
    public Player() {}

    public Player(Integer playerId, String name, String fullName, String age, Integer indexId) {
        this.playerId = playerId;
        this.name = name;
        this.fullName = fullName;
        this.age = age;
        this.indexId = indexId;
    }

    // Getters and Setters
    public Integer getPlayerId() { return playerId; }
    public void setPlayerId(Integer playerId) { this.playerId = playerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public Integer getIndexId() { return indexId; }
    public void setIndexId(Integer indexId) { this.indexId = indexId; }

    public List<PlayerIndex> getIndices() { return indices; }
    public void setIndices(List<PlayerIndex> indices) { this.indices = indices; }
}