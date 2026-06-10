# arap（mock 业务服务）

对标公司 `apps/arap`：一个独立发布的业务服务，配套自己的库结构与升级脚本。
本仓库只放**业务源码 + DB 脚本**，CI/CD 流水线在 `jenkins-config/arap`。

```
arap/
├── pom.xml                       # com.demo:arap:1.0.0
├── src/main/java/.../ArapApplication.java   # JDBC 连 PG + HTTP :8801
└── db/
    ├── schema.sql                # 基线库结构（seq=1）
    ├── data.sql                  # 初始数据
    └── upgrade/V2__add_status.sql# 增量升级（对标 dbtools 差量 SQL）
```

## 在公司路径中的位置

CI 把本仓打成 jar（聚合 + JDBC），在临时库灌 `schema+data+upgrade` 出基准 dump，
再对比目标环境库版本生成增量升级 SQL，打进镜像；CD 对目标库执行升级 SQL 后起服务。
