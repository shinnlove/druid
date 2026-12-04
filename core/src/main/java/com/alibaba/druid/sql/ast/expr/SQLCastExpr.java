/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Arrays;
import java.util.List;

/** 通用 SQL 的 CAST 表达式节点，保存 isTry、表达式、SQL 数据类型等。 */
public class SQLCastExpr extends SQLExprImpl implements SQLObjectWithDataType, SQLReplaceable {
    protected boolean isTry;
    protected SQLExpr expr;
    protected SQLDataType dataType;
    protected SQLExpr format;

    public SQLCastExpr() {
    }

    public SQLCastExpr(SQLExpr expr, SQLDataType dataType) {
        setExpr(expr);
        setDataType(dataType);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return this.expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLCastExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 取得 format 对应的 SQLExpr 子结构。 */
    public SQLExpr getFormat() {
        return format;
    }

    /** 设置 format，并把传入子节点的父引用指向当前 SQLCastExpr，使其能回溯所属语法结构。 */
    public void setFormat(SQLExpr format) {
        if (format != null) {
            format.setParent(this);
        }
        this.format = format;
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return this.dataType;
    }

    public long dateTypeHashCode() {
        if (this.dataType == null) {
            return 0;
        }

        return this.dataType.nameHashCode64();
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLCastExpr，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType dataType) {
        if (dataType != null) {
            dataType.setParent(this);
        }
        this.dataType = dataType;
    }

    /** 将当前 SQLCastExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.expr != null) {
                this.expr.accept(visitor);
            }

            if (this.dataType != null) {
                this.dataType.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    @Override
    public List getChildren() {
        return Arrays.asList(this.expr, this.dataType);
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLCastExpr castExpr = (SQLCastExpr) o;

        if (isTry != castExpr.isTry) {
            return false;
        }
        if (expr != null ? !expr.equals(castExpr.expr) : castExpr.expr != null) {
            return false;
        }
        return dataType != null ? dataType.equals(castExpr.dataType) : castExpr.dataType == null;
    }

    /** 按表达式、SQL 数据类型组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = (isTry ? 1 : 0);
        result = 31 * result + (expr != null ? expr.hashCode() : 0);
        result = 31 * result + (dataType != null ? dataType.hashCode() : 0);
        return result;
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType computeDataType() {
        return dataType;
    }

    /** 构造 SQLCastExpr 的副本，表达式、SQL 数据类型使用各自的 clone 复制。 */
    public SQLCastExpr clone() {
        SQLCastExpr x = new SQLCastExpr();
        x.isTry = isTry;
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        if (dataType != null) {
            x.setDataType(dataType.clone());
        }
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr(target);
            return true;
        }
        return false;
    }

    /** 读取 SQLCastExpr 上保存的 isTry 标志。 */
    public boolean isTry() {
        return isTry;
    }

    /** 将 isTry 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setTry(boolean aTry) {
        isTry = aTry;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this);
    }
}
