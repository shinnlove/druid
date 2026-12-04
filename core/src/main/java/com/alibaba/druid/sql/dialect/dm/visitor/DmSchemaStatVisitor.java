package com.alibaba.druid.sql.dialect.dm.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;

/** 遍历 dm 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class DmSchemaStatVisitor extends SchemaStatVisitor implements DmASTVisitor {
    /** 构造时将 dm 方言传给父类作为解析或输出上下文。 */
    public DmSchemaStatVisitor() {
        super(DbType.dm);
    }

    /** 通过父类构造入口传递 repository。 */
    public DmSchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }
}
