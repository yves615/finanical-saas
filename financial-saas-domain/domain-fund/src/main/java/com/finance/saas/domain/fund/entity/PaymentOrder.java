package com.finance.saas.domain.fund.entity;

import com.finance.saas.common.core.exception.BusinessException;
import com.finance.saas.domain.expense.entity.ExpenseReport;
import com.finance.saas.domain.fund.valueobject.PayeeAccount;
import com.finance.saas.domain.fund.valueobject.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 付款单聚合根
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrder implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long paymentOrderId;
    private String tenantId;
    private String paymentOrderNo;
    private Long expenseReportId;
    private String expenseReportNo;
    private BigDecimal amount;
    private String currency;
    private PayeeAccount payeeAccount;
    private PaymentStatus status;
    private String paymentChannel;
    private String transactionNo;
    private String failureReason;
    private LocalDateTime createTime;
    private LocalDateTime paymentTime;

    /**
     * 根据报销单创建付款单
     */
    public static PaymentOrder createFromExpense(ExpenseReport expenseReport, PayeeAccount payeeAccount) {
        return PaymentOrder.builder()
                .tenantId(expenseReport.getTenantId())
                .expenseReportId(expenseReport.getExpenseReportId())
                .expenseReportNo(expenseReport.getExpenseReportNo())
                .amount(expenseReport.getTotalAmount().getAmount())
                .currency(expenseReport.getTotalAmount().getCurrency())
                .payeeAccount(payeeAccount)
                .status(PaymentStatus.PENDING)
                .paymentChannel("BANK_TRANSFER")
                .createTime(LocalDateTime.now())
                .build();
    }

    /**
     * 执行支付
     */
    public void executePay() {
        if (this.status != PaymentStatus.PENDING) {
            throw new BusinessException("只有待支付状态才能执行支付");
        }
        this.status = PaymentStatus.PROCESSING;
    }

    /**
     * 支付成功回调
     */
    public void onPaySuccess(String transactionNo) {
        if (this.status != PaymentStatus.PROCESSING) {
            throw new BusinessException("当前状态不允许标记为成功");
        }
        this.status = PaymentStatus.SUCCESS;
        this.transactionNo = transactionNo;
        this.paymentTime = LocalDateTime.now();
    }

    /**
     * 支付失败回调
     */
    public void onPayFail(String reason) {
        if (this.status != PaymentStatus.PROCESSING) {
            throw new BusinessException("当前状态不允许标记为失败");
        }
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
    }
}
