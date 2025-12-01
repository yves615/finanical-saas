package com.finance.saas.expense.domain.valueobject;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报销状态值对象
 *
 * @author Financial System
 */
@Getter
@AllArgsConstructor
public enum ExpenseStatus {
    
    /**
     * 草稿
     */
    DRAFT("DRAFT", "草稿"),
    
    /**
     * 待审批
     */
    PENDING_APPROVAL("PENDING_APPROVAL", "待审批"),
    
    /**
     * 审批中
     */
    IN_APPROVAL("IN_APPROVAL", "审批中"),
    
    /**
     * 审批通过
     */
    APPROVED("APPROVED", "审批通过"),
    
    /**
     * 审批驳回
     */
    REJECTED("REJECTED", "审批驳回"),
    
    /**
     * 待付款
     */
    PENDING_PAYMENT("PENDING_PAYMENT", "待付款"),
    
    /**
     * 已付款
     */
    PAID("PAID", "已付款"),
    
    /**
     * 已关闭
     */
    CLOSED("CLOSED", "已关闭");

    private final String code;
    private final String name;

    /**
     * 是否允许提交
     */
    public boolean canSubmit() {
        return this == DRAFT;
    }

    /**
     * 是否允许审批
     */
    public boolean canApprove() {
        return this == PENDING_APPROVAL || this == IN_APPROVAL;
    }

    /**
     * 是否允许付款
     */
    public boolean canPay() {
        return this == APPROVED || this == PENDING_PAYMENT;
    }
}
