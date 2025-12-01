package com.finance.saas.domain.reconciliation.repository;

import com.finance.saas.domain.reconciliation.entity.ReconciliationTask;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 对账任务仓储接口
 *
 * @author Financial System
 */
public interface ReconciliationTaskRepository {
    
    ReconciliationTask save(ReconciliationTask task);
    Optional<ReconciliationTask> findById(Long taskId);
    List<ReconciliationTask> findByDate(String tenantId, LocalDate date);
}
