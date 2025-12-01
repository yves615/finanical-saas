package com.finance.saas.expense.domain.event;

import com.finance.saas.common.core.domain.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 报销单审批通过事件
 * 
 * 用途: 触发自动生成凭证流程
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseReportApprovedEvent implements DomainEvent {
    
    private static final long serialVersionUID = 1L;

    /**
     * 事件ID
     */
    private String eventId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 报销单ID
     */
    private Long expenseReportId;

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
    private BigDecimal totalAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 审批人ID
     */
    private String approverId;

    /**
     * 审批时间戳
     */
    private Long timestamp;

    @Override
    public String getEventType() {
        return "ExpenseReportApproved";
    }
}
