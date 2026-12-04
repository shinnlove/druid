package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** bigquery 方言的 EXPORT DATA 语句节点，保存连接对象、选项集合、asSelect。 */
public class BigQueryExportDataStatement extends SQLStatementImpl implements BigQueryObject {
    private SQLExprTableSource connection;
    private final List<SQLAssignItem> options = new ArrayList<>();
    private SQLStatement asSelect;

    public BigQueryExportDataStatement() {
        dbType = DbType.bigquery;
    }

    /** 取得连接对象对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getConnection() {
        return connection;
    }

    /** 设置连接对象，并把传入子节点的父引用指向当前 BigQueryExportDataStatement，使其能回溯所属语法结构。 */
    public void setConnection(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.connection = x;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 取得 asSelect 对应的 SQLStatement 子结构。 */
    public SQLStatement getAsSelect() {
        return asSelect;
    }

    /** 设置 asSelect，并把传入子节点的父引用指向当前 BigQueryExportDataStatement，使其能回溯所属语法结构。 */
    public void setAsSelect(SQLStatement x) {
        if (x != null) {
            x.setParent(this);
        }
        this.asSelect = x;
    }

    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            accept0((BigQueryVisitor) v);
        }
    }

    /** 将当前 BigQueryExportDataStatement 交给 BigQueryVisitor。访问器要求继续时，依次访问连接对象、选项集合、asSelect，最后回调 endVisit。 */
    @Override
    public void accept0(BigQueryVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, connection);
            acceptChild(v, options);
            acceptChild(v, asSelect);
        }
        v.endVisit(this);
    }
}
