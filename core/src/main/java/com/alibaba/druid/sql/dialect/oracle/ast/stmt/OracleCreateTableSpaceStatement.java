package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/**
 * oracle 方言的 CREATE TABLE SPACE 语句节点，保存名称节点、SQL 文本。
 *
 * @author gaoWL
 */
public class OracleCreateTableSpaceStatement extends OracleStatementImpl implements SQLCreateStatement, OracleStatement {
    private SQLName name;

    private String sql;

    /** 将当前 OracleCreateTableSpaceStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    @Override
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 读取 SQL 文本，结果来自当前对象的 sql 字段。 */
    public String getSql() {
        return sql;
    }

    /** 更新 SQL 文本，后续读取使用当前字段 sql。 */
    public void setSql(String sql) {
        this.sql = sql;
    }
}
