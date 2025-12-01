package com.finance.saas.domain.expense.valueobject;

import com.finance.saas.common.core.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 报销金额值对象
 *
 * @author Financial System
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseAmount implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 创建报销金额
     */
    public static ExpenseAmount of(BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("报销金额必须大于0");
        }
        if (currency == null || currency.isBlank()) {
            throw new BusinessException("币种不能为空");
        }
        return new ExpenseAmount(amount, currency);
    }

    /**
     * 创建人民币报销金额
     */
    public static ExpenseAmount ofCNY(BigDecimal amount) {
        return of(amount, "CNY");
    }

    /**
     * 金额相加
     */
    public ExpenseAmount add(ExpenseAmount other) {
        if (!this.currency.equals(other.currency)) {
            throw new BusinessException("不同币种的金额不能相加");
        }
        return new ExpenseAmount(this.amount.add(other.amount), this.currency);
    }

    /**
     * 是否超过限额
     */
    public boolean exceedsLimit(BigDecimal limit) {
        return this.amount.compareTo(limit) > 0;
    }
}
