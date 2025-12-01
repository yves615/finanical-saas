package com.finance.saas.domain.expense.entity;

import com.finance.saas.common.core.exception.BusinessException;
import com.finance.saas.domain.expense.valueobject.ExpenseAmount;
import com.finance.saas.domain.expense.valueobject.ExpenseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 费用报销单聚合根
 * 
 * DDD聚合根职责:
 * 1. 管理整个报销单的生命周期
 * 2. 封装业务规则和状态转换逻辑
 * 3. 对外提供业务行为方法,而不是简单的getter/setter
 * 4. 维护数据一致性边界
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseReport implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 报销单ID
     */
    private Long expenseReportId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 报销单号
     */
    private String expenseReportNo;

    /**
     * 报销人ID
     */
    private String applicantId;

    /**
     * 报销人姓名
     */
    private String applicantName;

    /**
     * 报销总金额
     */
    private ExpenseAmount totalAmount;

    /**
     * 报销状态
     */
    private ExpenseStatus status;

    /**
     * 报销明细列表
     */
    @Builder.Default
    private List<ExpenseItem> items = new ArrayList<>();

    /**
     * 审批记录列表
     */
    @Builder.Default
    private List<ApprovalRecord> approvalRecords = new ArrayList<>();

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 版本号(乐观锁)
     */
    private Integer version;

    // ==================== 领域行为方法 ====================

    /**
     * 创建新的报销单(工厂方法)
     */
    public static ExpenseReport create(String tenantId, String applicantId, String applicantName) {
        return ExpenseReport.builder()
                .tenantId(tenantId)
                .applicantId(applicantId)
                .applicantName(applicantName)
                .status(ExpenseStatus.DRAFT)
                .totalAmount(ExpenseAmount.ofCNY(BigDecimal.ZERO))
                .items(new ArrayList<>())
                .approvalRecords(new ArrayList<>())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .version(0)
                .build();
    }

    /**
     * 添加报销明细
     */
    public void addItem(ExpenseItem item) {
        if (this.status != ExpenseStatus.DRAFT) {
            throw new BusinessException("只有草稿状态才能添加报销明细");
        }
        item.setExpenseReportId(this.expenseReportId);
        this.items.add(item);
        this.recalculateTotalAmount();
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 提交报销单
     */
    public void submit() {
        if (!this.status.canSubmit()) {
            throw new BusinessException("当前状态不允许提交: " + this.status.getName());
        }
        if (this.items.isEmpty()) {
            throw new BusinessException("报销明细不能为空");
        }
        
        this.status = ExpenseStatus.PENDING_APPROVAL;
        this.updateTime = LocalDateTime.now();
        
        // TODO: 发布领域事件 ExpenseReportSubmittedEvent
    }

    /**
     * 审批通过
     */
    public void approve(String approverId, String approverName, String comment) {
        if (!this.status.canApprove()) {
            throw new BusinessException("当前状态不允许审批: " + this.status.getName());
        }
        
        // 创建审批记录
        ApprovalRecord record = ApprovalRecord.approved(approverId, approverName, comment);
        record.setExpenseReportId(this.expenseReportId);
        this.approvalRecords.add(record);
        
        // 更新状态
        this.status = ExpenseStatus.APPROVED;
        this.updateTime = LocalDateTime.now();
        
        // TODO: 发布领域事件 ExpenseReportApprovedEvent
    }

    /**
     * 审批驳回
     */
    public void reject(String approverId, String approverName, String reason) {
        if (!this.status.canApprove()) {
            throw new BusinessException("当前状态不允许审批: " + this.status.getName());
        }
        
        // 创建审批记录
        ApprovalRecord record = ApprovalRecord.rejected(approverId, approverName, reason);
        record.setExpenseReportId(this.expenseReportId);
        this.approvalRecords.add(record);
        
        // 更新状态
        this.status = ExpenseStatus.REJECTED;
        this.updateTime = LocalDateTime.now();
        
        // TODO: 发布领域事件 ExpenseReportRejectedEvent
    }

    /**
     * 发起付款
     */
    public void initiatePayment() {
        if (!this.status.canPay()) {
            throw new BusinessException("当前状态不允许付款: " + this.status.getName());
        }
        
        this.status = ExpenseStatus.PENDING_PAYMENT;
        this.updateTime = LocalDateTime.now();
        
        // TODO: 发布领域事件 ExpensePaymentInitiatedEvent
    }

    /**
     * 标记为已付款
     */
    public void markAsPaid() {
        if (this.status != ExpenseStatus.PENDING_PAYMENT) {
            throw new BusinessException("只有待付款状态才能标记为已付款");
        }
        
        this.status = ExpenseStatus.PAID;
        this.updateTime = LocalDateTime.now();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 重新计算总金额
     */
    private void recalculateTotalAmount() {
        if (this.items.isEmpty()) {
            this.totalAmount = ExpenseAmount.ofCNY(BigDecimal.ZERO);
            return;
        }
        
        ExpenseAmount total = this.items.get(0).getAmount();
        for (int i = 1; i < this.items.size(); i++) {
            total = total.add(this.items.get(i).getAmount());
        }
        this.totalAmount = total;
    }

    /**
     * 检查金额是否超过限额
     */
    public boolean checkAmountLimit(BigDecimal limit) {
        return this.totalAmount.exceedsLimit(limit);
    }
}
