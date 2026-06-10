-- 增量升级 V2：给应收单增加核销状态字段。对标公司 dbtools 差量升级 SQL
ALTER TABLE ar_bill ADD COLUMN IF NOT EXISTS status text DEFAULT '未核销';
UPDATE ar_bill SET status = '已核销' WHERE bill_no = 'AR-0001';

UPDATE meta_schema_version SET seq = 2;
INSERT INTO meta_buildtime(version, buildtime) VALUES ('1.0.1', 'upgrade-v2');
