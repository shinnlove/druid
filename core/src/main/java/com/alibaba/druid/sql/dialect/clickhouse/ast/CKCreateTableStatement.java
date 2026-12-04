package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKey;
import com.alibaba.druid.sql.dialect.clickhouse.visitor.CKASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** clickhouse 方言的 CK CREATE TABLE 语句节点，保存 settings、primaryKey、sampleBy 等。 */
public class CKCreateTableStatement extends SQLCreateTableStatement {
    protected final List<SQLAssignItem> settings = new ArrayList<SQLAssignItem>();
    private SQLPrimaryKey primaryKey;
    private SQLExpr sampleBy;

    private SQLExpr ttl;
    private String onClusterName;

    /** 构造时将 clickhouse 方言传给父类作为解析或输出上下文。 */
    public CKCreateTableStatement() {
        super(DbType.clickhouse);
    }

    /** 取得 sampleBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getSampleBy() {
        return sampleBy;
    }

    /** 设置 sampleBy，并把传入子节点的父引用指向当前 CKCreateTableStatement，使其能回溯所属语法结构。 */
    public void setSampleBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.sampleBy = x;
    }

    /** 返回对象持有的 settings 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getSettings() {
        return settings;
    }

    /** 取得 primaryKey 对应的 SQLPrimaryKey 子结构。 */
    public SQLPrimaryKey getPrimaryKey() {
        return primaryKey;
    }

    /** 设置 primaryKey，并把传入子节点的父引用指向当前 CKCreateTableStatement，使其能回溯所属语法结构。 */
    public void setPrimaryKey(SQLPrimaryKey primaryKey) {
        if (primaryKey != null) {
            primaryKey.setParent(this);
        }
        this.primaryKey = primaryKey;
    }

    /** 取得 ttl 对应的 SQLExpr 子结构。 */
    public SQLExpr getTtl() {
        return ttl;
    }

    /** 设置 ttl，并把传入子节点的父引用指向当前 CKCreateTableStatement，使其能回溯所属语法结构。 */
    public void setTtl(SQLExpr ttl) {
        if (ttl != null) {
            ttl.setParent(this);
        }
        this.ttl = ttl;
    }

    /** 读取 CKCreateTableStatement 保存的 onClusterName 字符串。 */
    public String getOnClusterName() {
        return onClusterName;
    }

    /** 将 onClusterName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnClusterName(String onClusterName) {
        this.onClusterName = onClusterName;
    }

    /** 将当前 CKCreateTableStatement 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof CKASTVisitor) {
            CKASTVisitor vv = (CKASTVisitor) v;
            if (vv.visit(this)) {
                acceptChild(vv);
            }
            vv.endVisit(this);
            return;
        }

        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }
}
