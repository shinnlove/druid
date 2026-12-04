package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 EXPORT TABLE 语句节点，保存表节点、分区定义、to 等。 */
public class SQLExportTableStatement extends SQLStatementImpl {
    private SQLExprTableSource table;
    private List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>();
    private SQLExpr to;
    private SQLExpr forReplication;

    public SQLExportTableStatement() {
        dbType = DbType.hive;
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLExportTableStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartition() {
        return partition;
    }

    /** 取得 to 对应的 SQLExpr 子结构。 */
    public SQLExpr getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLExportTableStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.to = x;
    }

    /** 取得 forReplication 对应的 SQLExpr 子结构。 */
    public SQLExpr getForReplication() {
        return forReplication;
    }

    /** 设置 forReplication，并把传入子节点的父引用指向当前 SQLExportTableStatement，使其能回溯所属语法结构。 */
    public void setForReplication(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.forReplication = x;
    }

    /** 将当前 SQLExportTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、分区定义、to、forReplication，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, table);
            acceptChild(v, partition);
            acceptChild(v, to);
            acceptChild(v, forReplication);
        }
        v.endVisit(this);
    }
}
