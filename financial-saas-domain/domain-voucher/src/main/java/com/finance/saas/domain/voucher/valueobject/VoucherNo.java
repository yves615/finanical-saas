package com.finance.saas.domain.voucher.valueobject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 凭证号值对象
 *
 * @author Financial System
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoucherNo implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 凭证号
     * 格式: VOU{会计期间}{流水号}
     * 示例: VOU202401000001
     */
    private String value;

    /**
     * 创建凭证号
     */
    public static VoucherNo of(String value) {
        return new VoucherNo(value);
    }

    /**
     * 生成凭证号
     */
    public static VoucherNo generate(String accountingPeriod, Long sequence) {
        String sequenceStr = String.format("%06d", sequence);
        return new VoucherNo("VOU" + accountingPeriod + sequenceStr);
    }
}
