package com.finance.saas.expense.domain.entity;

import com.finance.saas.expense.domain.valueobject.ExpenseAmount;
import com.finance.saas.expense.domain.valueobject.ExpenseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 报销明细实体
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseItem implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long itemId;

    /**
     * 报销单ID
     */
    private Long expenseReportId;

    /**
     * 报销类型
     */
    private ExpenseType expenseType;

    /**
     * 报销金额
     */
    private ExpenseAmount amount;

    /**
     * 发生日期
     */
    private LocalDate occurredDate;

    /**
     * 报销说明
     */
    private String description;

    /**
     * 附件URL
     */
    private String attachmentUrl;

    /**
     * 创建报销明细
     */
    public static ExpenseItem create(ExpenseType expenseType, ExpenseAmount amount, 
                                    LocalDate occurredDate, String description) {
        return ExpenseItem.builder()
                .expenseType(expenseType)
                .amount(amount)
                .occurredDate(occurredDate)
                .description(description)
                .build();
    }
}
