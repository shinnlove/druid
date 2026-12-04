package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLDropStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.FullTextType;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 DROP FULL TEXT 语句节点，保存类型标记、名称节点。 */
public class MysqlDropFullTextStatement extends MySqlStatementImpl implements SQLDropStatement {
    private FullTextType type;

    private SQLName name;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MysqlDropFullTextStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public FullTextType getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(FullTextType type) {
        this.type = type;
    }

    /** 将当前 MysqlDropFullTextStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

}
