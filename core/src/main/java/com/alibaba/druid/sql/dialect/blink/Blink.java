package com.alibaba.druid.sql.dialect.blink;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;

/** 集中保存 blink 的 SQLDialect 实例，解析和输出组件可以引用同一套方言元数据。 */
public class Blink {
    public static final SQLDialect DIALECT = SQLDialect.of(DbType.blink);
}
