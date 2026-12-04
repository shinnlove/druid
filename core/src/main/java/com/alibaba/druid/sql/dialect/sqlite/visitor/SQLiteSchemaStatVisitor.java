package com.alibaba.druid.sql.dialect.sqlite.visitor;

import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;

/** 遍历 sqlite 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class SQLiteSchemaStatVisitor extends SchemaStatVisitor implements SQLiteASTVisitor {
    public SQLiteSchemaStatVisitor() {
    }

    /** 通过父类构造入口传递 repository。 */
    public SQLiteSchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }
}
