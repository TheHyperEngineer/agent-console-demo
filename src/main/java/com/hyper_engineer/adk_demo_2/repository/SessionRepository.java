package com.hyper_engineer.adk_demo_2.repository;

import com.hyper_engineer.adk_demo_2.entity.SessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<SessionEntity, String> {

    List<SessionEntity> findByAppNameAndUserIdOrderByLastUpdateMsDesc(String appName, String userId);
}
