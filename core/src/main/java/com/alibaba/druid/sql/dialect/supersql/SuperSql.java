package com.alibaba.druid.sql.dialect.supersql;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;

/** 集中保存 supersql 的 SQLDialect 实例，解析和输出组件可以引用同一套方言元数据。 */
public class SuperSql {
    public static final SQLDialect DIALECT = SQLDialect.of(DbType.supersql);
}
