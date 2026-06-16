package com.gei.saccounty.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SACCOUNTY_MAP_CONFIG")
public class MapConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "MAP_CONFIG_ID")
    private Long id;

    @Column(name = "APP_ID")
    private String appId;

    @Lob
    @Column(name = "CONFIG_JSON")
    private String configJson;

    @Column(name = "CREATED_AT")
    private Instant createdAt;

    @Column(name = "UPDATED_AT")
    private Instant updatedAt;

    public MapConfig() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAppId() { return appId; }
    public void setAppId(String appId) { this.appId = appId; }
    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
