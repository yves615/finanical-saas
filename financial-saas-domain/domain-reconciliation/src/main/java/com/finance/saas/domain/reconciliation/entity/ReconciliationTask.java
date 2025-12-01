package com.finance.saas.domain.reconciliation.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 对账任务聚合根
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationTask implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long taskId;
    private String tenantId;
    private LocalDate reconciliationDate;
    private String status;
    private Integer totalCount;
    private Integer matchedCount;
    private Integer unmatchedCount;
    @Builder.Default
    private List<ReconciliationRecord> records = new ArrayList<>();

    /**
     * 执行对账
     */
    public void executeReconciliation(List<BankStatement> bankStatements, 
                                     List<com.finance.saas.domain.fund.entity.PaymentOrder> paymentOrders) {
        this.status = "PROCESSING";
        this.totalCount = bankStatements.size();
        this.matchedCount = 0;
        this.unmatchedCount = 0;
        
        // 简化的对账逻辑
        for (BankStatement statement : bankStatements) {
            boolean matched = false;
            for (com.finance.saas.domain.fund.entity.PaymentOrder order : paymentOrders) {
                if (statement.getAmount().compareTo(order.getAmount()) == 0) {
                    ReconciliationRecord record = ReconciliationRecord.builder()
                            .bankStatementId(statement.getStatementId())
                            .paymentOrderId(order.getPaymentOrderId())
                            .matchStatus("MATCHED")
                            .build();
                    this.records.add(record);
                    this.matchedCount++;
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                this.unmatchedCount++;
            }
        }
        
        this.status = this.unmatchedCount > 0 ? "HAS_DIFFERENCE" : "COMPLETED";
    }
}
