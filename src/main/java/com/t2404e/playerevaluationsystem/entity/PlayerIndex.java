package com.t2404e.playerevaluationsystem.entity;

public class PlayerIndex {
    private Integer id;
    private Integer playerId;
    private Integer indexId;
    private Float value;

    // Tạm thời để lưu thông tin Indexer để dễ hiển thị trên FE
    private String indexName;
    private Float valueMin;
    private Float valueMax;

    // Constructors
    public PlayerIndex() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getPlayerId() { return playerId; }
    public void setPlayerId(Integer playerId) { this.playerId = playerId; }

    public Integer getIndexId() { return indexId; }
    public void setIndexId(Integer indexId) { this.indexId = indexId; }

    public Float getValue() { return value; }
    public void setValue(Float value) { this.value = value; }

    // Getters/Setters tạm thời
    public String getIndexName() { return indexName; }
    public void setIndexName(String indexName) { this.indexName = indexName; }

    public Float getValueMin() { return valueMin; }
    public void setValueMin(Float valueMin) { this.valueMin = valueMin; }

    public Float getValueMax() { return valueMax; }
    public void setValueMax(Float valueMax) { this.valueMax = valueMax; }
}
