package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 DATA TYPE REF 表达式节点，保存 SQL 数据类型。 */
public class SQLDataTypeRefExpr extends SQLExprImpl {
    private SQLDataType dataType;

    /** 初始化 SQLDataTypeRefExpr，保存 SQL 数据类型。 */
    public SQLDataTypeRefExpr(SQLDataType dataType) {
        this.dataType = dataType;
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return dataType;
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLDataTypeRefExpr，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dataType = x;
    }

    /** 比较节点时使用 SQL 数据类型。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLDataTypeRefExpr that = (SQLDataTypeRefExpr) o;

        return dataType != null ? dataType.equals(that.dataType) : that.dataType == null;
    }

    /** 按 SQL 数据类型组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        return dataType != null ? dataType.hashCode() : 0;
    }

    /** 将当前 SQLDataTypeRefExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问 SQL 数据类型，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, dataType);
        }
        v.endVisit(this);
    }

    /** 构造 SQLDataTypeRefExpr 的副本，SQL 数据类型使用各自的 clone 复制。 */
    @Override
    public SQLExpr clone() {
        return new SQLDataTypeRefExpr(
                dataType == null
                        ? null
                        : dataType.clone());
    }
}
