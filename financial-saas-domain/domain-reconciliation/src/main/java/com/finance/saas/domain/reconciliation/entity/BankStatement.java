package com.finance.saas.domain.reconciliation.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 银行流水实体
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankStatement implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long statementId;
    private String tenantId;
    private String bankStatementNo;
    private BigDecimal amount;
    private String transactionType;
    private LocalDate transactionDate;
    private String counterpartyName;
    private String counterpartyAccount;
    private String remark;
}
