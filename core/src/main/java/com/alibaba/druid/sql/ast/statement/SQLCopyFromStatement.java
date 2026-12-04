package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 COPY FROM 语句节点，保存表节点、列清单、FROM 子句中的数据来源等。 */
public class SQLCopyFromStatement extends SQLStatementImpl {
    private SQLExprTableSource table;
    private final List<SQLName> columns = new ArrayList<SQLName>();
    private SQLExpr from;
    private SQLExpr accessKeyId;
    private SQLExpr accessKeySecret;
    private final List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();
    private final List<SQLAssignItem> partitions = new ArrayList<SQLAssignItem>();

    /** 将当前 SQLCopyFromStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、列清单、分区清单、FROM 子句中的数据来源等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, table);
            acceptChild(v, columns);
            acceptChild(v, partitions);
            acceptChild(v, from);
            acceptChild(v, options);
        }
        v.endVisit(this);
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLCopyFromStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLExpr 子结构。 */
    public SQLExpr getFrom() {
        return from;
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 SQLCopyFromStatement，使其能回溯所属语法结构。 */
    public void setFrom(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.from = x;
    }

    /** 取得 accessKeyId 对应的 SQLExpr 子结构。 */
    public SQLExpr getAccessKeyId() {
        return accessKeyId;
    }

    /** 设置 accessKeyId，并把传入子节点的父引用指向当前 SQLCopyFromStatement，使其能回溯所属语法结构。 */
    public void setAccessKeyId(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.accessKeyId = x;
    }

    /** 取得 accessKeySecret 对应的 SQLExpr 子结构。 */
    public SQLExpr getAccessKeySecret() {
        return accessKeySecret;
    }

    /** 设置 accessKeySecret，并把传入子节点的父引用指向当前 SQLCopyFromStatement，使其能回溯所属语法结构。 */
    public void setAccessKeySecret(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.accessKeySecret = x;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }
}
