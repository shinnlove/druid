package com.alibaba.druid.sql.dialect.hive.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** hive 方言的 MSCK REPAIR 语句节点，保存表节点、数据库名、addPartitions。 */
public class HiveMsckRepairStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLExprTableSource table;
    private SQLName database;
    private boolean addPartitions;

    /** 构造时将 hive 方言传给父类作为解析或输出上下文。 */
    public HiveMsckRepairStatement() {
        super(DbType.hive);
    }

    /** 将通用访问器分派到 HiveASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 HiveMsckRepairStatement 交给 HiveASTVisitor。访问器要求继续时，依次访问表节点、数据库名，最后回调 endVisit。 */
    protected void accept0(HiveASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, table);
            this.acceptChild(visitor, database);
        }
        visitor.endVisit(this);
    }

    /** 读取 HiveMsckRepairStatement 上保存的 addPartitions 标志。 */
    public boolean isAddPartitions() {
        return addPartitions;
    }

    /** 将 addPartitions 标志写入当前 HiveMsckRepairStatement 实例。 */
    public void setAddPartitions(boolean addPartitions) {
        this.addPartitions = addPartitions;
    }

    /** 读取表节点，结果来自当前对象的 table 字段。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 HiveMsckRepairStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    public void setTable(SQLExpr x) {
        if (x == null) {
            this.table = null;
            return;
        }

        setTable(new SQLExprTableSource(x));
    }

    /** 读取数据库名，结果来自当前对象的 database 字段。 */
    public SQLName getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 HiveMsckRepairStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.database = x;
    }
}
