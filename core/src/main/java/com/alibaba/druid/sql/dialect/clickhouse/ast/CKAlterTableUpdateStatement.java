package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLUpdateSetItem;
import com.alibaba.druid.sql.dialect.clickhouse.visitor.CKASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** clickhouse 方言的 CK ALTER TABLE UPDATE 语句节点，保存子项列表、partitionId、WHERE 筛选条件。 */
public class CKAlterTableUpdateStatement extends CKAlterTableStatement {
    protected final List<SQLUpdateSetItem> items = new ArrayList<SQLUpdateSetItem>();
    private SQLName partitionId;
    protected SQLExpr where;

    /** 通过父类构造入口传递 dbType。 */
    public CKAlterTableUpdateStatement(DbType dbType) {
        super(dbType);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLUpdateSetItem> getItems() {
        return items;
    }

    /** 取得 partitionId 对应的 SQLName 子结构。 */
    public SQLName getPartitionId() {
        return partitionId;
    }

    /** 把传入的 SQLName 直接保存为 partitionId。 */
    public void setPartitionId(SQLName partitionId) {
        this.partitionId = partitionId;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 将当前 CKAlterTableUpdateStatement 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof CKASTVisitor) {
            CKASTVisitor vv = (CKASTVisitor) v;
            if (vv.visit(this)) {
                acceptChild(vv, this.getTableName());
                acceptChild(vv, this.getClusterName());
                acceptChild(vv, this.getItems());
                acceptChild(vv, this.getWhere());
            }
            vv.endVisit(this);
        }
    }
}
