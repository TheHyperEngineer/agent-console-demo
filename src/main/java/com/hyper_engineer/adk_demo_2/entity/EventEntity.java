package com.hyper_engineer.adk_demo_2.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_events_session_ts", columnList = "session_id,timestamp_ms")
})
public class EventEntity {

    @Id
    @Column(name = "id", length = 100)
    private String id;

    @Column(name = "session_id", nullable = false, length = 100)
    private String sessionId;

    @Lob
    @Column(name = "payload", columnDefinition = "CLOB", nullable = false)
    private String payloadJson;

    @Column(name = "timestamp_ms", nullable = false)
    private long timestampMs;

    public EventEntity() {
    }

    public EventEntity(String id, String sessionId, String payloadJson, long timestampMs) {
        this.id = id;
        this.sessionId = sessionId;
        this.payloadJson = payloadJson;
        this.timestampMs = timestampMs;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }

    public long getTimestampMs() {
        return timestampMs;
    }

    public void setTimestampMs(long timestampMs) {
        this.timestampMs = timestampMs;
    }
}