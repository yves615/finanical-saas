package com.finance.saas.domain.voucher.entity;

import com.finance.saas.common.core.exception.BusinessException;
import com.finance.saas.domain.expense.entity.ExpenseReport;
import com.finance.saas.domain.expense.valueobject.ExpenseType;
import com.finance.saas.domain.voucher.valueobject.AccountSubject;
import com.finance.saas.domain.voucher.valueobject.VoucherNo;
import com.finance.saas.domain.voucher.valueobject.VoucherStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 会计凭证聚合根
 *
 * @author Financial System
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountingVoucher implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 凭证ID
     */
    private Long voucherId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 凭证号
     */
    private VoucherNo voucherNo;

    /**
     * 会计期间
     */
    private String accountingPeriod;

    /**
     * 凭证日期
     */
    private LocalDate voucherDate;

    /**
     * 凭证状态
     */
    private VoucherStatus status;

    /**
     * 凭证分录列表
     */
    @Builder.Default
    private List<VoucherEntry> entries = new ArrayList<>();

    /**
     * 来源单据类型
     */
    private String sourceType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

    /**
     * 制单人
     */
    private String creator;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    // ==================== 领域行为方法 ====================

    /**
     * 根据报销单自动生成凭证
     */
    public static AccountingVoucher generateFromExpense(ExpenseReport expenseReport, String accountingPeriod) {
        AccountingVoucher voucher = AccountingVoucher.builder()
                .tenantId(expenseReport.getTenantId())
                .accountingPeriod(accountingPeriod)
                .voucherDate(LocalDate.now())
                .status(VoucherStatus.DRAFT)
                .sourceType("EXPENSE_REPORT")
                .sourceId(expenseReport.getExpenseReportId())
                .creator("SYSTEM")
                .entries(new ArrayList<>())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        // 根据报销类型生成分录
        expenseReport.getItems().forEach(item -> {
            ExpenseType expenseType = item.getExpenseType();
            BigDecimal amount = item.getAmount().getAmount();
            
            // 借方: 管理费用
            AccountSubject debitSubject = AccountSubject.managementExpense(
                    expenseType.getAccountSubjectCode(), 
                    expenseType.getName());
            VoucherEntry debitEntry = VoucherEntry.debit(
                    debitSubject, 
                    amount, 
                    item.getDescription());
            voucher.addEntry(debitEntry);
        });

        // 贷方: 银行存款
        VoucherEntry creditEntry = VoucherEntry.credit(
                AccountSubject.bankDeposit(),
                expenseReport.getTotalAmount().getAmount(),
                "支付报销款-" + expenseReport.getApplicantName());
        voucher.addEntry(creditEntry);

        return voucher;
    }

    /**
     * 添加分录
     */
    public void addEntry(VoucherEntry entry) {
        if (this.status != VoucherStatus.DRAFT) {
            throw new BusinessException("只有草稿状态才能添加分录");
        }
        entry.setVoucherId(this.voucherId);
        this.entries.add(entry);
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 校验借贷平衡
     */
    public boolean validateBalance() {
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;

        for (VoucherEntry entry : entries) {
            if ("DEBIT".equals(entry.getDirection())) {
                debitTotal = debitTotal.add(entry.getAmount());
            } else if ("CREDIT".equals(entry.getDirection())) {
                creditTotal = creditTotal.add(entry.getAmount());
            }
        }

        return debitTotal.compareTo(creditTotal) == 0;
    }

    /**
     * 凭证过账
     */
    public void post() {
        if (this.status != VoucherStatus.DRAFT && this.status != VoucherStatus.PENDING) {
            throw new BusinessException("当前状态不允许过账: " + this.status.getName());
        }

        if (!validateBalance()) {
            throw new BusinessException("借贷不平衡,无法过账");
        }

        this.status = VoucherStatus.POSTED;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 凭证冲销
     */
    public AccountingVoucher reverse() {
        if (this.status != VoucherStatus.POSTED) {
            throw new BusinessException("只有已过账凭证才能冲销");
        }

        // 创建冲销凭证
        AccountingVoucher reversalVoucher = AccountingVoucher.builder()
                .tenantId(this.tenantId)
                .accountingPeriod(this.accountingPeriod)
                .voucherDate(LocalDate.now())
                .status(VoucherStatus.DRAFT)
                .sourceType("REVERSAL")
                .sourceId(this.voucherId)
                .creator("SYSTEM")
                .entries(new ArrayList<>())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        // 反向生成分录
        for (VoucherEntry entry : this.entries) {
            String reverseDirection = "DEBIT".equals(entry.getDirection()) ? "CREDIT" : "DEBIT";
            VoucherEntry reversalEntry = VoucherEntry.builder()
                    .direction(reverseDirection)
                    .accountSubject(entry.getAccountSubject())
                    .amount(entry.getAmount())
                    .summary("冲销-" + entry.getSummary())
                    .build();
            reversalVoucher.addEntry(reversalEntry);
        }

        // 标记原凭证为已冲销
        this.status = VoucherStatus.REVERSED;
        this.updateTime = LocalDateTime.now();

        return reversalVoucher;
    }
}
