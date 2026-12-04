package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 EXSTORE 语句节点，保存表节点、分区清单。 */
public class OdpsExstoreStatement extends OdpsStatementImpl {
    private SQLExprTableSource table;
    private final List<SQLAssignItem> partitions = new ArrayList<>();

    /** 将当前 OdpsExstoreStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问表节点、分区清单，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, table);
            acceptChild(v, partitions);
        }
        v.endVisit(this);
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 OdpsExstoreStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }
}
