package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PRIVILEGE ITEM 语法节点，保存 action、列清单。 */
public class SQLPrivilegeItem extends SQLObjectImpl {
    private SQLExpr action;
    private List<SQLName> columns = new ArrayList<SQLName>();

    /** 取得 action 对应的 SQLExpr 子结构。 */
    public SQLExpr getAction() {
        return action;
    }

    /** 把传入的 SQLExpr 直接保存为 action。 */
    public void setAction(SQLExpr action) {
        this.action = action;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 将当前 SQLPrivilegeItem 交给 SQLASTVisitor。访问器要求继续时，依次访问 action、列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, action);
            acceptChild(v, this.columns);
        }
        v.endVisit(this);
    }
}
