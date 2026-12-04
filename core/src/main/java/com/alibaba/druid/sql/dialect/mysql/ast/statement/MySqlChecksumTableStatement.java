package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 CHECKSUM TABLE 语句节点，保存 tables、quick、extended。 */
public class MySqlChecksumTableStatement extends MySqlStatementImpl {
    private final List<SQLExprTableSource> tables = new ArrayList<SQLExprTableSource>();

    private boolean quick;
    private boolean extended;

    public MySqlChecksumTableStatement() {
    }

    /** 追加表节点，并把传入子节点的父引用指向当前 MySqlChecksumTableStatement，使其能回溯所属语法结构。 */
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

    /** 读取 MySqlChecksumTableStatement 上保存的 quick 标志。 */
    public boolean isQuick() {
        return quick;
    }

    /** 将 quick 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setQuick(boolean quick) {
        this.quick = quick;
    }

    /** 读取 MySqlChecksumTableStatement 上保存的 extended 标志。 */
    public boolean isExtended() {
        return extended;
    }

    /** 将 extended 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExtended(boolean extended) {
        this.extended = extended;
    }

    /** 将当前 MySqlChecksumTableStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 tables，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tables);
        }
        visitor.endVisit(this);
    }
}
