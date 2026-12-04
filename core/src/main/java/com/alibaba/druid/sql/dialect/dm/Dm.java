package com.alibaba.druid.sql.dialect.dm;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;

/** 集中保存 dm 的 SQLDialect 实例，解析和输出组件可以引用同一套方言元数据。 */
public class Dm {
    public static final SQLDialect DIALECT = SQLDialect.of(DbType.dm);
}
