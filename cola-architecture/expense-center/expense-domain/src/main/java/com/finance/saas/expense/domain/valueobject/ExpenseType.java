package com.finance.saas.expense.domain.valueobject;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报销类型值对象
 *
 * @author Financial System
 */
@Getter
@AllArgsConstructor
public enum ExpenseType {
    
    /**
     * 差旅费
     */
    TRAVEL("TRAVEL", "差旅费", "6602"),
    
    /**
     * 办公费
     */
    OFFICE("OFFICE", "办公费", "6603"),
    
    /**
     * 招待费
     */
    ENTERTAINMENT("ENTERTAINMENT", "业务招待费", "6627");

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 对应会计科目编码
     */
    private final String accountSubjectCode;

    /**
     * 根据编码获取报销类型
     */
    public static ExpenseType fromCode(String code) {
        for (ExpenseType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的报销类型: " + code);
    }
}
