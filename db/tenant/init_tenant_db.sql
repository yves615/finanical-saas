-- =============================================
-- 租户数据库表结构脚本
-- 适用于所有租户数据库
-- 数据库命名: finance_tenant_{tenantId}
-- =============================================

-- 注意: 此脚本需要针对每个租户数据库执行

-- 费用报销单表
CREATE TABLE IF NOT EXISTS expense_report (
    expense_report_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报销单ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    expense_report_no VARCHAR(50) NOT NULL COMMENT '报销单号',
    applicant_id VARCHAR(50) NOT NULL COMMENT '报销人ID',
    applicant_name VARCHAR(100) NOT NULL COMMENT '报销人姓名',
    total_amount DECIMAL(18,2) NOT NULL COMMENT '报销总金额',
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    status VARCHAR(30) NOT NULL COMMENT '报销状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    version INT NOT NULL DEFAULT 0 COMMENT '版本号(乐观锁)',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    INDEX idx_tenant (tenant_id),
    INDEX idx_applicant (applicant_id),
    INDEX idx_status (status),
    INDEX idx_report_no (expense_report_no),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用报销单表';

-- 报销明细表
CREATE TABLE IF NOT EXISTS expense_item (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '明细ID',
    expense_report_id BIGINT NOT NULL COMMENT '报销单ID',
    expense_type VARCHAR(50) NOT NULL COMMENT '报销类型',
    amount DECIMAL(18,2) NOT NULL COMMENT '报销金额',
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    occurred_date DATE NOT NULL COMMENT '发生日期',
    description VARCHAR(500) COMMENT '报销说明',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    INDEX idx_report_id (expense_report_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销明细表';

-- 审批记录表
CREATE TABLE IF NOT EXISTS approval_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    expense_report_id BIGINT NOT NULL COMMENT '报销单ID',
    approver_id VARCHAR(50) NOT NULL COMMENT '审批人ID',
    approver_name VARCHAR(100) NOT NULL COMMENT '审批人姓名',
    approval_result VARCHAR(20) NOT NULL COMMENT '审批结果',
    comment VARCHAR(500) COMMENT '审批意见',
    approval_time DATETIME NOT NULL COMMENT '审批时间',
    INDEX idx_report_id (expense_report_id),
    INDEX idx_approver (approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 会计凭证表(分表示例: accounting_voucher_0 ~ accounting_voucher_15)
CREATE TABLE IF NOT EXISTS accounting_voucher_0 (
    voucher_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '凭证ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    voucher_no VARCHAR(50) NOT NULL COMMENT '凭证号',
    accounting_period VARCHAR(10) NOT NULL COMMENT '会计期间 YYYYMM',
    voucher_date DATE NOT NULL COMMENT '凭证日期',
    status VARCHAR(20) NOT NULL COMMENT '凭证状态',
    source_type VARCHAR(50) COMMENT '来源单据类型',
    source_id BIGINT COMMENT '来源单据ID',
    creator VARCHAR(50) NOT NULL COMMENT '制单人',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    INDEX idx_voucher_no (voucher_no),
    INDEX idx_period (accounting_period),
    INDEX idx_date (voucher_date),
    INDEX idx_source (source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会计凭证表_0';

-- 创建其他分表 (1-15)
-- 实际使用时需要创建 accounting_voucher_1 到 accounting_voucher_15

-- 凭证分录表(分表: voucher_entry_0 ~ voucher_entry_15)
CREATE TABLE IF NOT EXISTS voucher_entry_0 (
    entry_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分录ID',
    voucher_id BIGINT NOT NULL COMMENT '凭证ID',
    direction VARCHAR(10) NOT NULL COMMENT '借贷方向: DEBIT/CREDIT',
    account_subject_code VARCHAR(20) NOT NULL COMMENT '科目编码',
    account_subject_name VARCHAR(100) NOT NULL COMMENT '科目名称',
    amount DECIMAL(18,2) NOT NULL COMMENT '金额',
    summary VARCHAR(200) COMMENT '摘要',
    INDEX idx_voucher (voucher_id),
    INDEX idx_subject (account_subject_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='凭证分录表_0';

-- 付款单表
CREATE TABLE IF NOT EXISTS payment_order (
    payment_order_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '付款单ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    payment_order_no VARCHAR(50) NOT NULL COMMENT '付款单号',
    expense_report_id BIGINT COMMENT '报销单ID',
    expense_report_no VARCHAR(50) COMMENT '报销单号',
    amount DECIMAL(18,2) NOT NULL COMMENT '付款金额',
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    payee_account_name VARCHAR(100) COMMENT '收款账户名称',
    payee_account_number VARCHAR(50) COMMENT '收款账号',
    payee_bank_name VARCHAR(100) COMMENT '收款银行',
    status VARCHAR(20) NOT NULL COMMENT '付款状态',
    payment_channel VARCHAR(50) COMMENT '付款渠道',
    transaction_no VARCHAR(100) COMMENT '交易流水号',
    failure_reason VARCHAR(500) COMMENT '失败原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    payment_time DATETIME COMMENT '付款时间',
    INDEX idx_tenant (tenant_id),
    INDEX idx_expense (expense_report_id),
    INDEX idx_status (status),
    INDEX idx_order_no (payment_order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款单表';

-- 对账任务表
CREATE TABLE IF NOT EXISTS reconciliation_task (
    task_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    reconciliation_date DATE NOT NULL COMMENT '对账日期',
    status VARCHAR(20) NOT NULL COMMENT '任务状态',
    total_count INT COMMENT '总记录数',
    matched_count INT COMMENT '已匹配数',
    unmatched_count INT COMMENT '未匹配数',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_tenant_date (tenant_id, reconciliation_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账任务表';

-- 对账记录表
CREATE TABLE IF NOT EXISTS reconciliation_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    bank_statement_id BIGINT COMMENT '银行流水ID',
    payment_order_id BIGINT COMMENT '付款单ID',
    match_status VARCHAR(20) NOT NULL COMMENT '匹配状态',
    difference_amount DECIMAL(18,2) COMMENT '差异金额',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_task (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账记录表';

-- 银行流水表
CREATE TABLE IF NOT EXISTS bank_statement (
    statement_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '流水ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    bank_statement_no VARCHAR(100) NOT NULL COMMENT '银行流水号',
    amount DECIMAL(18,2) NOT NULL COMMENT '金额',
    transaction_type VARCHAR(20) NOT NULL COMMENT '交易类型',
    transaction_date DATE NOT NULL COMMENT '交易日期',
    counterparty_name VARCHAR(200) COMMENT '对方户名',
    counterparty_account VARCHAR(50) COMMENT '对方账号',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_tenant (tenant_id),
    INDEX idx_date (transaction_date),
    INDEX idx_statement_no (bank_statement_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='银行流水表';
