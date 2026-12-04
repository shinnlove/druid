package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/**
 * oracle 方言的 ALTER PACKAGE 语句节点，保存名称节点、compile、主体等。
 *
 * @author gaoWL
 */
public class OracleAlterPackageStatement extends OracleStatementImpl implements SQLAlterStatement, OracleStatement {
    private SQLName name;

    private boolean compile;

    private boolean body;

    private boolean pack;

    /** 将当前 OracleAlterPackageStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 读取 OracleAlterPackageStatement 上保存的 compile 标志。 */
    public boolean isCompile() {
        return compile;
    }

    /** 将 compile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompile(boolean compile) {
        this.compile = compile;
    }

    /** 读取主体，结果来自当前对象的 body 字段。 */
    public boolean isBody() {
        return body;
    }

    /** 更新主体，后续读取使用当前字段 body。 */
    public void setBody(boolean body) {
        this.body = body;
    }

    /** 读取 OracleAlterPackageStatement 上保存的 pack 标志。 */
    public boolean isPack() {
        return pack;
    }

    /** 将 pack 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPack(boolean pack) {
        this.pack = pack;
    }

}
