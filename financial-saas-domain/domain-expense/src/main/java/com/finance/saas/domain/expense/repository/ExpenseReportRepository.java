package com.finance.saas.domain.expense.repository;

import com.finance.saas.domain.expense.entity.ExpenseReport;

import java.util.List;
import java.util.Optional;

/**
 * 报销单仓储接口
 * 
 * DDD仓储职责:
 * 1. 领域层定义接口,基础设施层实现
 * 2. 使用领域对象而不是PO对象
 * 3. 封装数据访问逻辑
 * 4. 提供领域级别的查询方法
 *
 * @author Financial System
 */
public interface ExpenseReportRepository {
    
    /**
     * 保存报销单
     */
    ExpenseReport save(ExpenseReport expenseReport);

    /**
     * 根据ID查询报销单
     */
    Optional<ExpenseReport> findById(Long expenseReportId);

    /**
     * 根据报销单号查询
     */
    Optional<ExpenseReport> findByExpenseReportNo(String expenseReportNo);

    /**
     * 查询报销人的报销单列表
     */
    List<ExpenseReport> findByApplicantId(String applicantId);

    /**
     * 查询待审批的报销单列表
     */
    List<ExpenseReport> findPendingApprovalReports(String tenantId);

    /**
     * 查询已审批通过待付款的报销单列表
     */
    List<ExpenseReport> findApprovedReports(String tenantId);

    /**
     * 删除报销单(逻辑删除)
     */
    void deleteById(Long expenseReportId);

    /**
     * 生成报销单号
     */
    String generateExpenseReportNo(String tenantId);
}
