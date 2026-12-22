package com.nextstep.api.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationEventRepository extends JpaRepository<ApplicationEventEntity, String> {
    List<ApplicationEventEntity> findByApplicationIdOrderByCreatedAtAsc(String applicationId);
}
