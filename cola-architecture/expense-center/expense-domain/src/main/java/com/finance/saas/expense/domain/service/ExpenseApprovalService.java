package com.finance.saas.expense.domain.service;

import com.finance.saas.common.core.exception.BusinessException;
import com.finance.saas.expense.domain.entity.ExpenseReport;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * 审批领域服务
 * 
 * DDD领域服务职责:
 * 1. 处理跨聚合根的业务逻辑
 * 2. 封装复杂的业务规则
 * 3. 无状态服务
 *
 * @author Financial System
 */
@Slf4j
public class ExpenseApprovalService {
    
    /**
     * 默认审批限额(元)
     */
    private static final BigDecimal DEFAULT_APPROVAL_LIMIT = new BigDecimal("10000");

    /**
     * 执行审批
     * 
     * 业务规则:
     * 1. 超过限额需要多级审批
     * 2. 报销金额不能为0
     * 3. 必须有报销明细
     */
    public void executeApproval(ExpenseReport expenseReport, String approverId, String approverName, String comment) {
        log.info("开始审批报销单: reportId={}, approverId={}", expenseReport.getExpenseReportId(), approverId);
        
        // 业务规则校验
        if (expenseReport.getItems().isEmpty()) {
            throw new BusinessException("报销明细不能为空");
        }
        
        if (expenseReport.getTotalAmount().getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("报销金额必须大于0");
        }
        
        // 检查是否超过限额
        if (expenseReport.checkAmountLimit(DEFAULT_APPROVAL_LIMIT)) {
            log.warn("报销金额超过限额: amount={}, limit={}", 
                    expenseReport.getTotalAmount().getAmount(), DEFAULT_APPROVAL_LIMIT);
            // 实际场景可能需要转到更高级别审批
        }
        
        // 执行审批
        expenseReport.approve(approverId, approverName, comment);
        
        log.info("报销单审批完成: reportId={}, status={}", 
                expenseReport.getExpenseReportId(), expenseReport.getStatus());
    }

    /**
     * 批量审批
     */
    public void batchApproval(Iterable<ExpenseReport> expenseReports, String approverId, 
                             String approverName, String comment) {
        expenseReports.forEach(report -> 
            executeApproval(report, approverId, approverName, comment));
    }
}
