package com.finance.saas.domain.voucher.valueobject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 会计科目值对象
 *
 * @author Financial System
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountSubject implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 科目编码
     */
    private String code;

    /**
     * 科目名称
     */
    private String name;

    /**
     * 科目级次
     */
    private Integer level;

    /**
     * 创建会计科目
     */
    public static AccountSubject of(String code, String name, Integer level) {
        return new AccountSubject(code, name, level);
    }

    /**
     * 常用科目 - 银行存款
     */
    public static AccountSubject bankDeposit() {
        return new AccountSubject("1002", "银行存款", 1);
    }

    /**
     * 常用科目 - 管理费用
     */
    public static AccountSubject managementExpense(String subCode, String subName) {
        return new AccountSubject(subCode, "管理费用-" + subName, 2);
    }
}
