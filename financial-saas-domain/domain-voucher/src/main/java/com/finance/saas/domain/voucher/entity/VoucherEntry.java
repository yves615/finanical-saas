package com.finance.saas.domain.voucher.entity;

import com.finance.saas.domain.voucher.valueobject.AccountSubject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 凭证分录实体
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoucherEntry implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 分录ID
     */
    private Long entryId;

    /**
     * 凭证ID
     */
    private Long voucherId;

    /**
     * 分录方向: DEBIT(借方) / CREDIT(贷方)
     */
    private String direction;

    /**
     * 会计科目
     */
    private AccountSubject accountSubject;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 创建借方分录
     */
    public static VoucherEntry debit(AccountSubject subject, BigDecimal amount, String summary) {
        return VoucherEntry.builder()
                .direction("DEBIT")
                .accountSubject(subject)
                .amount(amount)
                .summary(summary)
                .build();
    }

    /**
     * 创建贷方分录
     */
    public static VoucherEntry credit(AccountSubject subject, BigDecimal amount, String summary) {
        return VoucherEntry.builder()
                .direction("CREDIT")
                .accountSubject(subject)
                .amount(amount)
                .summary(summary)
                .build();
    }
}
