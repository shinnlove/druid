package com.alibaba.druid.sql.dialect.bigquery.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;

/** 遍历 bigquery 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class BigQuerySchemaStatVisitor extends SchemaStatVisitor implements BigQueryVisitor {
    /** 构造时将 bigquery 方言传给父类作为解析或输出上下文。 */
    public BigQuerySchemaStatVisitor() {
        super(DbType.bigquery);
    }

    /** 通过父类构造入口传递 repository。 */
    public BigQuerySchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }
}
