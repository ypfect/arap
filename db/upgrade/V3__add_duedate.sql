-- 增量升级 V3：给应收单增加到期日字段。验证"对比数据"只挑增量
ALTER TABLE ar_bill ADD COLUMN IF NOT EXISTS due_date date;
UPDATE ar_bill SET due_date = DATE '2026-12-31' WHERE bill_no = 'AR-0001';

UPDATE meta_schema_version SET seq = 3;
INSERT INTO meta_buildtime(version, buildtime) VALUES ('1.0.2', 'upgrade-v3');
