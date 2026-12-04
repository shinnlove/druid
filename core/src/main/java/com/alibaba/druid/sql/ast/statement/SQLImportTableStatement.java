package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 IMPORT TABLE 语句节点，保存 extenal、表节点、分区定义等。 */
public class SQLImportTableStatement extends SQLStatementImpl {
    private boolean extenal;
    private SQLExprTableSource table;
    private List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>();
    private SQLExpr from;
    private SQLExpr location;
    // for ads
    private SQLIntegerExpr version;
    private boolean usingBuild;

    public SQLImportTableStatement() {
        dbType = DbType.hive;
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLImportTableStatement，使其能回溯所属语法结构。 */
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

    /** 取得 FROM 子句中的数据来源对应的 SQLExpr 子结构。 */
    public SQLExpr getFrom() {
        return from;
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 SQLImportTableStatement，使其能回溯所属语法结构。 */
    public void setFrom(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.from = x;
    }

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 SQLImportTableStatement，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /** 将当前 SQLImportTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、分区定义、FROM 子句中的数据来源、location 等，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, table);
            acceptChild(v, partition);
            acceptChild(v, from);
            acceptChild(v, location);
            acceptChild(v, version);
        }
        v.endVisit(this);
    }

    /** 取得 version 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getVersion() {
        return version;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 version。 */
    public void setVersion(SQLIntegerExpr version) {
        this.version = version;
    }

    /** 读取 SQLImportTableStatement 上保存的 usingBuild 标志。 */
    public boolean isUsingBuild() {
        return usingBuild;
    }

    /** 将 usingBuild 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUsingBuild(boolean usingBuild) {
        this.usingBuild = usingBuild;
    }

    /** 读取 SQLImportTableStatement 上保存的 extenal 标志。 */
    public boolean isExtenal() {
        return extenal;
    }

    /** 将 extenal 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExtenal(boolean extenal) {
        this.extenal = extenal;
    }
}
