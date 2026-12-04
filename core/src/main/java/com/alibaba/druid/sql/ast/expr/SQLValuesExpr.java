package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 VALUES 表达式节点，保存值列表。 */
public class SQLValuesExpr extends SQLExprImpl implements SQLReplaceable {
    private List<SQLListExpr> values = new ArrayList<SQLListExpr>();

    /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
    public List<SQLListExpr> getValues() {
        return values;
    }

    /** 将当前 SQLValuesExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问值列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, values);
        }
        visitor.endVisit(this);
    }

    /** 比较节点时使用值列表。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLValuesExpr that = (SQLValuesExpr) o;

        return values.equals(that.values);
    }

    /** 由 values.hashCode 完成返回值计算。 */
    @Override
    public int hashCode() {
        return values.hashCode();
    }

    /** 构造 SQLValuesExpr 的副本，值使用各自的 clone 复制。 */
    @Override
    public SQLExpr clone() {
        SQLValuesExpr x = new SQLValuesExpr();

        for (SQLListExpr value : values) {
            SQLListExpr value2 = value.clone();
            value2.setParent(x);
            x.values.add(value2);
        }

        return x;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) == expr) {
                target.setParent(this);
                values.set(i, (SQLListExpr) target);
                return true;
            }
        }
        return false;
    }

    /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return values;
    }
}
