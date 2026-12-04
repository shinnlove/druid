package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;

import java.util.ArrayList;
import java.util.List;

/** bigquery 方言的 CREATE TABLE 语句节点，保存分区子句、排序规则。 */
public class BigQueryCreateTableStatement
        extends SQLCreateTableStatement {
    protected final List<SQLExpr> partitionBy = new ArrayList<>();
    private SQLExpr collate;

    /** 返回对象持有的 partitionBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartitionBy() {
        return partitionBy;
    }

    /** 新建 BigQueryCreateTableStatement，交给 cloneTo 复制节点内容后返回。 */
    public BigQueryCreateTableStatement clone() {
        BigQueryCreateTableStatement x = new BigQueryCreateTableStatement();
        cloneTo(x);
        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    protected void cloneTo(BigQueryCreateTableStatement x) {
        super.cloneTo(x);
        for (SQLExpr item : partitionBy) {
            SQLExpr cloned = item.clone();
            cloned.setParent(x);
            x.partitionBy.add(cloned);
        }
    }

    /** 取得排序规则对应的 SQLExpr 子结构。 */
    public SQLExpr getCollate() {
        return collate;
    }

    /** 把传入的 SQLExpr 直接保存为排序规则。 */
    public void setCollate(SQLExpr collate) {
        this.collate = collate;
    }
}
