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
import com.alibaba.druid.util.FnvHash;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 通用 SQL 的 AGGREGATE 表达式节点，保存选项、keep、filter 等。 */
public class SQLAggregateExpr extends SQLMethodInvokeExpr implements Serializable, SQLReplaceable {
    private static final long serialVersionUID = 1L;

    protected SQLAggregateOption option;

    protected SQLKeep keep;
    protected SQLExpr filter;
    protected SQLOver over;
    protected SQLName overRef;
    protected SQLOrderBy orderBy;
    protected SQLExpr limit;
    protected boolean withinGroup;

    // For BigQuery scenario.
    protected boolean ignoreNulls;

    // For BigQuery scenario.
    protected boolean respectNulls;

    /** 初始化 SQLAggregateExpr，保存函数或方法名、ignoreNulls、respectNulls。 */
    public SQLAggregateExpr(String methodName) {
        this.methodName = methodName;
        this.ignoreNulls = false;
        this.respectNulls = false;
    }

    /** 初始化 SQLAggregateExpr，保存函数或方法名、选项、ignoreNulls 等。 */
    public SQLAggregateExpr(String methodName, SQLAggregateOption option) {
        this.methodName = methodName;
        this.option = option;
        this.ignoreNulls = false;
        this.respectNulls = false;
    }

    /** 初始化 SQLAggregateExpr，保存函数或方法名、选项、ignoreNulls 等。 */
    public SQLAggregateExpr(String methodName, SQLAggregateOption option, SQLExpr... arguments) {
        this.methodName = methodName;
        this.option = option;
        this.ignoreNulls = false;
        this.respectNulls = false;
        if (arguments != null) {
            for (SQLExpr argument : arguments) {
                if (argument != null) {
                    addArgument(argument);
                }
            }
        }
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLAggregateExpr，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.orderBy = x;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLExpr 子结构。 */
    public SQLExpr getLimit() {
        return limit;
    }

    /** 设置 LIMIT 结果集范围，并把传入子节点的父引用指向当前 SQLAggregateExpr，使其能回溯所属语法结构。 */
    public void setLimit(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.limit = x;
    }

    /** 取得选项对应的 SQLAggregateOption 子结构。 */
    public SQLAggregateOption getOption() {
        return this.option;
    }

    /** 把传入的 SQLAggregateOption 直接保存为选项。 */
    public void setOption(SQLAggregateOption option) {
        this.option = option;
    }

    /** 以 option 等于 SQLAggregateOption.DISTINCT 为成立条件。 */
    public boolean isDistinct() {
        return option == SQLAggregateOption.DISTINCT;
    }

    /** 取得 over 对应的 SQLOver 子结构。 */
    public SQLOver getOver() {
        return over;
    }

    /** 设置 over，并把传入子节点的父引用指向当前 SQLAggregateExpr，使其能回溯所属语法结构。 */
    public void setOver(SQLOver x) {
        if (x != null) {
            x.setParent(this);
        }
        this.over = x;
    }

    /** 取得 overRef 对应的 SQLName 子结构。 */
    public SQLName getOverRef() {
        return overRef;
    }

    /** 设置 overRef，并把传入子节点的父引用指向当前 SQLAggregateExpr，使其能回溯所属语法结构。 */
    public void setOverRef(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.overRef = x;
    }

    /** 取得 keep 对应的 SQLKeep 子结构。 */
    public SQLKeep getKeep() {
        return keep;
    }

    /** 设置 keep，并把传入子节点的父引用指向当前 SQLAggregateExpr，使其能回溯所属语法结构。 */
    public void setKeep(SQLKeep keep) {
        if (keep != null) {
            keep.setParent(this);
        }
        this.keep = keep;
    }

    /** 读取 SQLAggregateExpr 上保存的 withinGroup 标志。 */
    public boolean isWithinGroup() {
        return withinGroup;
    }

    /** 将 withinGroup 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithinGroup(boolean withinGroup) {
        this.withinGroup = withinGroup;
    }

    //为了兼容之前的逻辑
    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    @Deprecated
    public SQLOrderBy getWithinGroup() {
        return orderBy;
    }

    /** 读取 SQLAggregateExpr 上保存的 ignoreNulls 标志。 */
    public boolean isIgnoreNulls() {
        return this.ignoreNulls;
    }

    /** 读取 SQLAggregateExpr 上保存的 ignoreNulls 标志。 */
    public boolean getIgnoreNulls() {
        return this.ignoreNulls;
    }

    /** 读取 SQLAggregateExpr 上保存的 respectNulls 标志。 */
    public boolean isRespectNulls() {
        return this.respectNulls;
    }

    /** 更新 ignoreNulls，同一字段也在 SQLAggregateExpr 中使用。 */
    public void setIgnoreNulls(boolean ignoreNulls) {
        this.ignoreNulls = ignoreNulls;
    }

    /** 更新 respectNulls，同一字段也在 SQLAggregateExpr 中使用。 */
    public void setRespectNulls(boolean respectNulls) {
        this.respectNulls = respectNulls;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this);
    }

    /** 将当前 SQLAggregateExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问 ORDER BY 排序子句、LIMIT 结果集范围，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            if (this.owner != null) {
                this.owner.accept(v);
            }

            for (SQLExpr arg : this.arguments) {
                if (arg != null) {
                    arg.accept(v);
                }
            }

            if (this.keep != null) {
                this.keep.accept(v);
            }

            if (this.filter != null) {
                this.filter.accept(v);
            }

            if (this.over != null) {
                this.over.accept(v);
            }

            if (this.overRef != null) {
                this.overRef.accept(v);
            }
            acceptChild(v, orderBy);
            acceptChild(v, limit);
        }

        v.endVisit(this);
    }

    /** 以子节点列表形式暴露实参列表、keep、over、ORDER BY 排序子句，供外部统一遍历。 */
    @Override
    public List getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        children.addAll(this.arguments);
        if (keep != null) {
            children.add(this.keep);
        }
        if (over != null) {
            children.add(over);
        }
        if (orderBy != null) {
            children.add(orderBy);
        }
        return children;
    }

    /** 取得 filter 对应的 SQLExpr 子结构。 */
    public SQLExpr getFilter() {
        return filter;
    }

    /** 设置 filter，并把传入子节点的父引用指向当前 SQLAggregateExpr，使其能回溯所属语法结构。 */
    public void setFilter(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.filter = x;
    }

    /** 比较节点时使用选项、keep、filter 等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }

        SQLAggregateExpr that = (SQLAggregateExpr) o;

        if (option != that.option) {
            return false;
        }
        if (keep != null ? !keep.equals(that.keep) : that.keep != null) {
            return false;
        }
        if (filter != null ? !filter.equals(that.filter) : that.filter != null) {
            return false;
        }
        if (over != null ? !over.equals(that.over) : that.over != null) {
            return false;
        }
        if (overRef != null ? !overRef.equals(that.overRef) : that.overRef != null) {
            return false;
        }
        if (orderBy != null ? !orderBy.equals(that.orderBy) : that.orderBy != null) {
            return false;
        }
        return ignoreNulls == that.ignoreNulls && respectNulls == that.respectNulls;
    }

    /** 按选项、keep、filter 等组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (option != null ? option.hashCode() : 0);
        result = 31 * result + (keep != null ? keep.hashCode() : 0);
        result = 31 * result + (filter != null ? filter.hashCode() : 0);
        result = 31 * result + (over != null ? over.hashCode() : 0);
        result = 31 * result + (overRef != null ? overRef.hashCode() : 0);
        result = 31 * result + (orderBy != null ? orderBy.hashCode() : 0);
        return result;
    }

    /** 构造 SQLAggregateExpr 的副本，arg、keep、over 等使用各自的 clone 复制。 */
    public SQLAggregateExpr clone() {
        SQLAggregateExpr x = new SQLAggregateExpr(methodName);

        x.option = option;

        for (SQLExpr arg : arguments) {
            x.addArgument(arg.clone());
        }

        if (keep != null) {
            x.setKeep(keep.clone());
        }

        if (over != null) {
            x.setOver(over.clone());
        }

        if (overRef != null) {
            x.setOverRef(overRef.clone());
        }

        if (orderBy != null) {
            x.setOrderBy(orderBy.clone());
        }

        // 修复listagg wthin group语句转换错误的问题
        // https://github.com/alibaba/druid/issues/5930
        x.setWithinGroup(withinGroup);

        x.ignoreNulls = ignoreNulls;

        if (attributes != null) {
            for (Map.Entry<String, Object> entry : attributes.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value instanceof SQLObject) {
                    value = ((SQLObject) value).clone();
                }
                x.putAttribute(key, value);
            }
        }

        return x;
    }

    public SQLDataType computeDataType() {
        if (resolvedReturnDataType != null) {
            return resolvedReturnDataType;
        }

        long hash = methodNameHashCode64();

        if (hash == FnvHash.Constants.COUNT
                || hash == FnvHash.Constants.ROW_NUMBER) {
            return SQLIntegerExpr.DATA_TYPE;
        }

        if (arguments.size() > 0) {
            SQLDataType dataType = arguments.get(0)
                    .computeDataType();
            if (dataType != null
                    && (dataType.nameHashCode64() != FnvHash.Constants.BOOLEAN)) {
                return dataType;
            }
        }

        if (hash == FnvHash.Constants.SUM) {
            return SQLNumberExpr.DATA_TYPE_DOUBLE;
        }

        if (hash == FnvHash.Constants.WM_CONCAT
                || hash == FnvHash.Constants.GROUP_CONCAT) {
            return SQLCharExpr.DATA_TYPE;
        }

        return null;
    }

    /** 按原子节点引用定位可替换项，可更新父节点、overRef。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (target == null) {
            return false;
        }

        for (int i = 0; i < arguments.size(); ++i) {
            if (arguments.get(i) == expr) {
                arguments.set(i, target);
                target.setParent(this);
                return true;
            }
        }

        if (overRef == expr) {
            setOverRef((SQLName) target);
            return true;
        }

        if (filter != null) {
            filter = target;
            target.setParent(this);
        }

        return false;
    }
}
