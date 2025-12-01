package com.finance.saas.domain.fund.valueobject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 收款账户信息值对象
 *
 * @author Financial System
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayeeAccount implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 账户号码
     */
    private String accountNumber;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 银行联行号
     */
    private String bankCode;

    public static PayeeAccount of(String accountName, String accountNumber, String bankName, String bankCode) {
        return new PayeeAccount(accountName, accountNumber, bankName, bankCode);
    }
}
