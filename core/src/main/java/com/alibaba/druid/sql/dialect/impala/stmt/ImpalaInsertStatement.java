package com.alibaba.druid.sql.dialect.impala.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.dialect.hive.ast.HiveInsertStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** impala 方言的 INSERT 语句节点，保存 insertHints、selectHints。 */
public class ImpalaInsertStatement extends HiveInsertStatement {
    public ImpalaInsertStatement() {
        this.dbType = DbType.impala;
    }

    private List<SQLHint> insertHints = new ArrayList<>();
    private List<SQLHint> selectHints = new ArrayList<>();

    /** 将当前节点内容复制到目标对象，提示元素使用各自的 clone 复制。 */
    public void cloneTo(ImpalaInsertStatement x) {
        super.cloneTo(x);
        for (SQLHint hint : insertHints) {
            SQLHint h2 = hint.clone();
            h2.setParent(x);
            x.insertHints.add(h2);
        }
        for (SQLHint hint : selectHints) {
            SQLHint h2 = hint.clone();
            h2.setParent(x);
            x.selectHints.add(h2);
        }
    }

    /** 将当前 ImpalaInsertStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 with、insertHints、表来源、分区清单等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, with);
            acceptChild(visitor, insertHints);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, partitions);
            acceptChild(visitor, valuesList);
            acceptChild(visitor, selectHints);
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 insertHints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLHint> getInsertHints() {
        return insertHints;
    }

    /** 将 insertHints 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setInsertHints(List<SQLHint> insertHints) {
        this.insertHints = insertHints;
    }

    /** 返回对象持有的 selectHints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLHint> getSelectHints() {
        return selectHints;
    }

    /** 将 selectHints 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setSelectHints(List<SQLHint> selectHint) {
        this.selectHints = selectHint;
    }
}
