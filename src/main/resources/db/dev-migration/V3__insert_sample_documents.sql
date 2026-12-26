INSERT INTO documents (
    title,
    file_name,
    file_type,
    status,
    storage_path,
    created_at,
    updated_at,
    deleted
)
VALUES
    ('2026年员工报销制度', 'expense-policy-2026.pdf', 'PDF', 'INDEXED',
     '/docs/2026/policy/expense-policy-2026.pdf',
     NOW() - INTERVAL '10 days', NOW() - INTERVAL '9 days', FALSE),

    ('IT资产领用与归还规范', 'it-asset-guide.docx', 'DOCX', 'INDEXED',
     '/docs/2026/it/it-asset-guide.docx',
     NOW() - INTERVAL '9 days', NOW() - INTERVAL '8 days', FALSE),

    ('知识库接入排障手册', 'rag-troubleshooting.md', 'MD', 'INDEXED',
     '/docs/2026/kb/rag-troubleshooting.md',
     NOW() - INTERVAL '8 days', NOW() - INTERVAL '7 days', FALSE),

    ('Q4销售指标明细表', 'q4-sales-metrics.xlsx', 'XLSX', 'PARSING',
     '/docs/2026/sales/q4-sales-metrics.xlsx',
     NOW() - INTERVAL '3 days', NOW() - INTERVAL '2 hours', FALSE),

    ('客服工单导出样本', 'tickets-sample.csv', 'CSV', 'PARSING',
     '/docs/2026/support/tickets-sample.csv',
     NOW() - INTERVAL '2 days', NOW() - INTERVAL '30 minutes', FALSE),

    ('新员工入职培训清单', 'onboarding-checklist.txt', 'TXT', 'UPLOADED',
     '/docs/2026/hr/onboarding-checklist.txt',
     NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day', FALSE),

    ('法务合同模板V3', 'contract-v3.pdf', 'PDF', 'UPLOADED',
     '/docs/2026/legal/contract-v3.pdf',
     NOW() - INTERVAL '6 hours', NOW() - INTERVAL '6 hours', FALSE),

    ('加密财务年报（待解锁）', 'annual-report-encrypted.pdf', 'PDF', 'FAILED',
     '/docs/2026/finance/annual-report-encrypted.pdf',
     NOW() - INTERVAL '4 days', NOW() - INTERVAL '3 days', FALSE),

    ('损坏的旧版架构图说明', 'legacy-arch-notes.docx', 'DOCX', 'FAILED',
     '/docs/2026/arch/legacy-arch-notes.docx',
     NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days', FALSE),

    ('历史差旅补贴标准', 'travel-2024.pdf', 'PDF', 'INDEXED',
     '/docs/archive/2024/travel-2024.pdf',
     NOW() - INTERVAL '30 days', NOW() - INTERVAL '25 days', TRUE),

    ('废弃接口联调记录', 'api-debug-old.txt', 'TXT', 'FAILED',
     '/docs/archive/dev/api-debug-old.txt',
     NOW() - INTERVAL '20 days', NOW() - INTERVAL '18 days', TRUE),

    ('未命名草稿文件', 'draft-01.md', 'MD', 'UPLOADED',
     '/docs/drafts/draft-01.md',
     NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days', TRUE);