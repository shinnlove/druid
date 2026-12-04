package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 GENERATED 表来源节点，保存子项列表、列清单、函数或方法名。 */
public class SQLGeneratedTableSource extends SQLTableSourceImpl
        implements SQLReplaceable {
    private final List<SQLExpr> items = new ArrayList<SQLExpr>();
    protected List<SQLName> columns = new ArrayList<SQLName>();
    private SQLIdentifierExpr methodName;

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return items;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 将当前 SQLGeneratedTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问函数或方法名、列清单、子项列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, methodName);
            acceptChild(v, columns);
            acceptChild(v, items);
            super.accept0(v);
        }
        v.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == expr) {
                target.setParent(this);
                items.set(i, target);
                return true;
            }
        }
        if (target instanceof SQLName) {
            SQLName targetName = (SQLName) target;
            for (int i = 0; i < columns.size(); i++) {
                if (columns.get(i) == expr) {
                    target.setParent(this);
                    columns.set(i, targetName);
                    return true;
                }
            }
        }
        if (target instanceof SQLIdentifierExpr) {
            if (methodName == expr) {
                target.setParent(this);
                methodName = (SQLIdentifierExpr) target;
                return true;
            }
        }
        return false;
    }

    /** 取得函数或方法名对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getMethodName() {
        return methodName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为函数或方法名。 */
    public void setMethodName(SQLIdentifierExpr methodName) {
        this.methodName = methodName;
    }
}
