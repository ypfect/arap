-- arap 初始业务数据。对标公司 init-sql/arap_*.sql 预置数据
INSERT INTO ar_bill(bill_no, customer, amount) VALUES
  ('AR-0001', '客户A', 1000.00),
  ('AR-0002', '客户B', 2500.50)
ON CONFLICT (bill_no) DO NOTHING;
