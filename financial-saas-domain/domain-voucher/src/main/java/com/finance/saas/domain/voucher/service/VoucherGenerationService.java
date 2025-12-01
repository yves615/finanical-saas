package com.finance.saas.domain.voucher.service;

import com.finance.saas.common.core.exception.BusinessException;
import com.finance.saas.domain.expense.entity.ExpenseReport;
import com.finance.saas.domain.voucher.entity.AccountingVoucher;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 凭证生成领域服务
 *
 * @author Financial System
 */
@Slf4j
public class VoucherGenerationService {
    
    private static final DateTimeFormatter PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");

    /**
     * 根据报销单生成凭证
     */
    public AccountingVoucher generateVoucherFromExpense(ExpenseReport expenseReport) {
        log.info("开始生成凭证: expenseReportId={}", expenseReport.getExpenseReportId());
        
        // 检查报销单状态
        if (expenseReport.getItems().isEmpty()) {
            throw new BusinessException("报销明细为空,无法生成凭证");
        }
        
        // 计算会计期间
        String accountingPeriod = LocalDate.now().format(PERIOD_FORMATTER);
        
        // 生成凭证
        AccountingVoucher voucher = AccountingVoucher.generateFromExpense(expenseReport, accountingPeriod);
        
        // 校验借贷平衡
        if (!voucher.validateBalance()) {
            log.error("凭证借贷不平衡: voucherId={}", voucher.getVoucherId());
            throw new BusinessException("凭证生成失败:借贷不平衡");
        }
        
        log.info("凭证生成成功: voucherId={}, period={}", voucher.getVoucherId(), accountingPeriod);
        return voucher;
    }
}
