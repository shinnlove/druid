package com.alibaba.druid.sql.dialect.bigquery;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;

/** 集中保存 bigquery 的 SQLDialect 实例，解析和输出组件可以引用同一套方言元数据。 */
public class BQ {
    public static final SQLDialect DIALECT = SQLDialect.of(DbType.bigquery);
}
