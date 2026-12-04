package com.alibaba.druid.sql.dialect.synapse.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerOutputVisitor;
import com.alibaba.druid.sql.dialect.synapse.Synapse;
import com.alibaba.druid.sql.dialect.synapse.ast.stmt.SynapseCreateTableStatement;

/** 将 synapse 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class SynapseOutputVisitor extends SQLServerOutputVisitor implements SynapseASTVisitor {
    /** 构造时将 synapse 方言传给父类作为解析或输出上下文。 */
    public SynapseOutputVisitor(StringBuilder appender) {
        super(appender, DbType.synapse, Synapse.dialect);
    }

    /** 构造时将 synapse 方言传给父类作为解析或输出上下文。 */
    public SynapseOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.synapse, Synapse.dialect, parameterized);
    }

    /**
     * 输出 SynapseCreateTableStatement 的 SQL 片段，涉及 IF NOT EXISTS 标志、表来源、列与约束的定义列表等，此分支使用 CREATE TABLE、IF NOT EXISTS 等关键字。
     */
    @Override
    public boolean visit(SynapseCreateTableStatement x) {
        print0(ucase ? "CREATE TABLE " : "create table ");

        if (x.isIfNotExists()) {
            print0(ucase ? "IF NOT EXISTS " : "if not exists ");
        }

        printTableSourceExpr(x.getTableSource().getExpr());

        printTableElements(x.getTableElementList());

        if (x.getSelect() != null) {
            println();
            print0(ucase ? "AS" : "as");
            println();
            x.getSelect().accept(this);
        }

        return false;
    }
}
