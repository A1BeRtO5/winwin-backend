package com.winwin.authapi.repository;

import com.winwin.authapi.entity.ProcessingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProcessingLogRepository extends JpaRepository<ProcessingLog, UUID> {
    List<ProcessingLog> findByUserId(UUID userId);
}
