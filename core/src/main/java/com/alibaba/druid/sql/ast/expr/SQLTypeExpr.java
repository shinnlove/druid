package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 TYPE 表达式节点，保存 SQL 数据类型、值。 */
public abstract class SQLTypeExpr extends SQLExprImpl implements SQLLiteralExpr, SQLValuableExpr, SQLReplaceable {
    protected SQLDataType dataType;
    protected Object value;

    /** 初始化 SQLTypeExpr，保存 SQL 数据类型。 */
    public SQLTypeExpr(SQLDataType sqlDataType) {
        if (sqlDataType != null) {
            sqlDataType.setParent(this);
        }
        this.dataType = sqlDataType;
    }

    /** 设置值，并把传入子节点的父引用指向当前 SQLTypeExpr，使其能回溯所属语法结构。 */
    public void setValue(Object value) {
        this.value = value;
        if (value instanceof SQLExpr) {
            ((SQLExpr) value).setParent(this);
        }
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLTypeExpr，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType dataType) {
        if (dataType != null) {
            dataType.setParent(this);
        }
        this.dataType = dataType;
    }
    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return dataType;
    }

    @Override
    public abstract Object getValue();

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }
    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    @Override
    public SQLDataType computeDataType() {
        return dataType;
    }
    /** 将当前 SQLTypeExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问 SQL 数据类型，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.dataType);
            if (this.value instanceof SQLExpr) {
                acceptChild(visitor, (SQLExpr) this.value);
            }
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新 SQL 数据类型、值。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (expr == this.dataType && target instanceof SQLDataType) {
            setDataType((SQLDataType) target);
            return true;
        }
        if (this.value instanceof SQLExpr && expr == this.value) {
            this.setValue(target);
            return true;
        }
        return false;
    }
    /** 按值组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        return result;
    }

    /** 比较节点时使用值。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLTypeExpr other = (SQLTypeExpr) obj;
        if (value == null) {
            if (other.value != null) {
                return false;
            }
        } else if (!value.equals(other.value)) {
            return false;
        }
        return true;
    }

    @Override
    public abstract SQLTypeExpr clone();
}
