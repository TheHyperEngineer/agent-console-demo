package com.hyper_engineer.adk_demo_2.repository;

import com.hyper_engineer.adk_demo_2.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, String> {

    List<EventEntity> findBySessionIdOrderByTimestampMsAsc(String sessionId);

    List<EventEntity> findBySessionIdAndTimestampMsGreaterThanOrderByTimestampMsAsc(String sessionId, long timestampMs);

    void deleteBySessionId(String sessionId);
}

