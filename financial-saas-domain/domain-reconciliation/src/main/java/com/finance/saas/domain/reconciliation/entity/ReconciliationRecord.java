package com.finance.saas.domain.reconciliation.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 对账记录实体
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long recordId;
    private Long taskId;
    private Long bankStatementId;
    private Long paymentOrderId;
    private String matchStatus;
    private BigDecimal differenceAmount;
    private String remark;
}
