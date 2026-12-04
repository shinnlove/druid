package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SYNC META 语句节点，保存 restrict、ignore、FROM 子句中的数据来源等。 */
public class SQLSyncMetaStatement extends SQLStatementImpl {
    private Boolean restrict;
    private Boolean ignore;

    private SQLName from;
    private SQLExpr like;

    /** 将当前 SQLSyncMetaStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 FROM 子句中的数据来源、LIKE 匹配条件，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, from);
            acceptChild(v, like);
        }
        v.endVisit(this);
    }

    /** 读取 SQLSyncMetaStatement 上保存的 restrict 标志。 */
    public Boolean getRestrict() {
        return restrict;
    }

    /** 将 restrict 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrict(Boolean restrict) {
        this.restrict = restrict;
    }

    /** 读取 SQLSyncMetaStatement 上保存的 ignore 标志。 */
    public Boolean getIgnore() {
        return ignore;
    }

    /** 将 ignore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnore(Boolean ignore) {
        this.ignore = ignore;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLName 子结构。 */
    public SQLName getFrom() {
        return from;
    }

    /** 把传入的 SQLName 直接保存为 FROM 子句中的数据来源。 */
    public void setFrom(SQLName from) {
        this.from = from;
    }

    /** 取得 LIKE 匹配条件对应的 SQLExpr 子结构。 */
    public SQLExpr getLike() {
        return like;
    }

    /** 把传入的 SQLExpr 直接保存为 LIKE 匹配条件。 */
    public void setLike(SQLExpr like) {
        this.like = like;
    }
}
