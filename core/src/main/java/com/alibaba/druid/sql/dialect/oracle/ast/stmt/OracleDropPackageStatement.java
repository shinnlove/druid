package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLDropStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/**
 * oracle 方言的 DROP PACKAGE 语句节点，保存名称节点、主体。
 *
 * @author gaoWL
 */
public class OracleDropPackageStatement extends OracleStatementImpl implements SQLDropStatement, OracleStatement {
    private SQLName name;

    private boolean body;

    /** 将当前 OracleDropPackageStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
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

    /** 读取主体，结果来自当前对象的 body 字段。 */
    public boolean isBody() {
        return body;
    }

    /** 更新主体，后续读取使用当前字段 body。 */
    public void setBody(boolean body) {
        this.body = body;
    }

}
