-- arap 基线库结构（seq=1）。对标公司 generated/*-ddl.sql + *-init.sql
CREATE TABLE IF NOT EXISTS meta_schema_version (seq int PRIMARY KEY);
CREATE TABLE IF NOT EXISTS meta_buildtime (id serial PRIMARY KEY, version text, buildtime text);
CREATE TABLE IF NOT EXISTS ar_bill (
  id serial PRIMARY KEY,
  bill_no text UNIQUE,
  customer text,
  amount numeric
);

INSERT INTO meta_schema_version(seq) VALUES (1) ON CONFLICT DO NOTHING;
INSERT INTO meta_buildtime(version, buildtime) VALUES ('1.0.0', 'baseline');
