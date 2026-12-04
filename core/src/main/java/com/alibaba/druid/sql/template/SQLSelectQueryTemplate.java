package com.alibaba.druid.sql.template;

import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.statement.SQLSelectQuery;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

public class SQLSelectQueryTemplate extends SQLObjectImpl implements SQLSelectQuery {
    private String text;

    public SQLSelectQueryTemplate() {
    }

    /** 初始化 SQLSelectQueryTemplate，保存文本。 */
    public SQLSelectQueryTemplate(String text) {
        this.text = text;
    }

    /** 读取文本，结果来自当前对象的 text 字段。 */
    public String getText() {
        return text;
    }

    /** 将当前 SQLSelectQueryTemplate 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }

    @Override
    public boolean isParenthesized() {
        return false;
    }

    @Override
    public void setParenthesized(boolean parenthesized) {
    }

    /** 构造 SQLSelectQueryTemplate 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public SQLSelectQueryTemplate clone() {
        return new SQLSelectQueryTemplate(text);
    }
}
