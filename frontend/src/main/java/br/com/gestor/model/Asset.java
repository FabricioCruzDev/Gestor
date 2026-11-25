package br.com.gestor.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Asset {
    private int id;
    private String ticker;
    private String name;

    @JsonProperty("asset_type")
    private String assetType;

    private String sector;

    @JsonProperty("is_active")
    private boolean isActive;

    @JsonProperty("created_at")
    private String createdAt;

    public int getId() {
        return id;
    }

    public String getTicker() {
        return ticker;
    }

    public String getName() {
        return name;
    }

    public String getAssetType() {
        return assetType;
    }

    public String getSector() {
        return sector;
    }

    public boolean isActive() {
        return isActive;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
