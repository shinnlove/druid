package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 CREATE FULL TEXT DICTIONARY 语句节点，保存名称节点、列节点、注释。 */
public class MysqlCreateFullTextDictionaryStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLName name;

    private SQLColumnDefinition column;

    private String comment;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MysqlCreateFullTextDictionaryStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得列节点对应的 SQLColumnDefinition 子结构。 */
    public SQLColumnDefinition getColumn() {
        return column;
    }

    /** 把传入的 SQLColumnDefinition 直接保存为列节点。 */
    public void setColumn(SQLColumnDefinition column) {
        this.column = column;
    }

    /** 读取注释，结果来自当前对象的 comment 字段。 */
    public String getComment() {
        return comment;
    }

    /** 更新注释，后续读取使用当前字段 comment。 */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /** 将当前 MysqlCreateFullTextDictionaryStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、列节点，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, column);
        }
        visitor.endVisit(this);
    }

}
