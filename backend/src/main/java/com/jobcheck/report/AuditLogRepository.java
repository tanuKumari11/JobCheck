package com.jobcheck.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop20ByOrderByIdDesc();

    List<AuditLog> findTop20ByUsernameOrderByIdDesc(String username);
}
