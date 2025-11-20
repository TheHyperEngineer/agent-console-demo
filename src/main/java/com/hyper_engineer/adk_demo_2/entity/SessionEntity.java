package com.hyper_engineer.adk_demo_2.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "sessions", indexes = {
        @Index(name = "idx_sessions_app_user", columnList = "app_name,user_id")
})
public class SessionEntity {

    @Id
    @Column(name = "id", length = 100)
    private String id;

    @Column(name = "app_name", nullable = false, length = 100)
    private String appName;

    @Column(name = "user_id", nullable = false, length = 100)
    private String userId;

    @Lob
    @Column(name = "state", columnDefinition = "CLOB")
    private String stateJson;

    @Column(name = "last_update_ms", nullable = false)
    private long lastUpdateMs;

    public SessionEntity() {
    }

    public SessionEntity(String id, String appName, String userId, String stateJson, long lastUpdateMs) {
        this.id = id;
        this.appName = appName;
        this.userId = userId;
        this.stateJson = stateJson;
        this.lastUpdateMs = lastUpdateMs;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getStateJson() {
        return stateJson;
    }

    public void setStateJson(String stateJson) {
        this.stateJson = stateJson;
    }

    public long getLastUpdateMs() {
        return lastUpdateMs;
    }

    public void setLastUpdateMs(long lastUpdateMs) {
        this.lastUpdateMs = lastUpdateMs;
    }
}