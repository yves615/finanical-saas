package com.finance.saas.domain.expense.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批记录实体
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    private Long recordId;

    /**
     * 报销单ID
     */
    private Long expenseReportId;

    /**
     * 审批人ID
     */
    private String approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批结果: APPROVED/REJECTED
     */
    private String approvalResult;

    /**
     * 审批意见
     */
    private String comment;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 创建审批通过记录
     */
    public static ApprovalRecord approved(String approverId, String approverName, String comment) {
        return ApprovalRecord.builder()
                .approverId(approverId)
                .approverName(approverName)
                .approvalResult("APPROVED")
                .comment(comment)
                .approvalTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建审批驳回记录
     */
    public static ApprovalRecord rejected(String approverId, String approverName, String reason) {
        return ApprovalRecord.builder()
                .approverId(approverId)
                .approverName(approverName)
                .approvalResult("REJECTED")
                .comment(reason)
                .approvalTime(LocalDateTime.now())
                .build();
    }
}
