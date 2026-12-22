package com.nextstep.api.moderation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<ReportEntity, String> {
    List<ReportEntity> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);
}
