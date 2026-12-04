package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 QUERY ALIAS 语句节点，保存 variant、缓存、语句对象。 */
public class OdpsQueryAliasStatement extends OdpsStatementImpl {
    private String variant;
    private boolean cache;
    private SQLSelectStatement statement;

    public OdpsQueryAliasStatement() {
    }

    /** 初始化 OdpsQueryAliasStatement，保存 variant、语句对象。 */
    public OdpsQueryAliasStatement(String variant, SQLSelectStatement statement) {
        this.variant = variant;
        this.statement = statement;
    }

    /** 将当前 OdpsQueryAliasStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问语句对象，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, statement);
        }
        v.endVisit(this);
    }

    /** 返回 variant 字段，同一属性也由 OdpsQueryAliasStatement 访问。 */
    public String getVariant() {
        return variant;
    }

    /** 更新 variant，同一字段也在 OdpsQueryAliasStatement 中使用。 */
    public void setVariant(String variant) {
        this.variant = variant;
    }

    /** 取得语句对象对应的 SQLSelectStatement 子结构。 */
    public SQLSelectStatement getStatement() {
        return statement;
    }

    /** 把传入的 SQLSelectStatement 直接保存为语句对象。 */
    public void setStatement(SQLSelectStatement statement) {
        this.statement = statement;
    }

    /** 读取缓存，结果来自当前对象的 cache 字段。 */
    public boolean isCache() {
        return cache;
    }

    /** 更新缓存，后续读取使用当前字段 cache。 */
    public void setCache(boolean cache) {
        this.cache = cache;
    }
}
