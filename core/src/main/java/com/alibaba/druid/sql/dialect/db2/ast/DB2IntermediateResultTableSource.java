package com.alibaba.druid.sql.dialect.db2.ast;

import com.alibaba.druid.sql.ast.statement.SQLTableSourceImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** db2 方言的 INTERMEDIATE RESULT 表来源节点。 */
public class DB2IntermediateResultTableSource extends SQLTableSourceImpl {
    @Override
    protected void accept0(SQLASTVisitor v) {
    }

    /** 列举 db2 方言节点的 Type 取值，包括 OldTable、NewTable、FinalTable。 */
    public static enum Type {
        OldTable,
        NewTable,
        FinalTable
    }
}
