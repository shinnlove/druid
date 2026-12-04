package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 CHECK TABLE 语句节点，保存 tables。 */
public class MySqlCheckTableStatement extends MySqlStatementImpl {
    private final List<SQLExprTableSource> tables = new ArrayList<SQLExprTableSource>();

    public MySqlCheckTableStatement() {
    }

    /** 追加表节点，并把传入子节点的父引用指向当前 MySqlCheckTableStatement，使其能回溯所属语法结构。 */
    public void addTable(SQLExprTableSource table) {
        if (table == null) {
            return;
        }

        table.setParent(this);
        tables.add(table);
    }

    /** 返回对象持有的 tables 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTables() {
        return tables;
    }

    /** 将当前 MySqlCheckTableStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 tables，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tables);
        }
        visitor.endVisit(this);
    }
}
