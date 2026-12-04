package com.alibaba.druid.sql.dialect.informix.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.informix.Informix;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;

/** 将 informix 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class InformixOutputVisitor extends SQLASTOutputVisitor {
    /** 以 appender, false 委托给同类构造入口，复用其初始化逻辑。 */
    public InformixOutputVisitor(StringBuilder appender) {
        this(appender, false);
    }

    /** 构造时将 informix 方言传给父类作为解析或输出上下文。 */
    public InformixOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.informix, Informix.DIALECT, parameterized);
    }

    /** 将 SKIP 等 SQL 片段写入访问器的输出。 */
    protected void printSelectListBefore(SQLSelectQueryBlock x) {
        print(' ');

        SQLLimit limit = x.getLimit();
        if (limit == null) {
            return;
        }

        SQLExpr offset = limit.getOffset();
        SQLExpr first = limit.getRowCount();
        if (offset != null) {
            print0(ucase ? "SKIP " : "skip ");
            offset.accept(this);
        }

        print0(ucase ? " FIRST " : " first ");
        first.accept(this);
        print(' ');
    }

    protected void printFetchFirst(SQLSelectQueryBlock x) {
        // ignore
    }
}
