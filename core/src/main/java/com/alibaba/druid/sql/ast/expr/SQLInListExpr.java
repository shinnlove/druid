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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 IN LIST 表达式节点，保存否定标志、表达式、targetList 列表等。 */
public final class SQLInListExpr extends SQLExprImpl implements SQLReplaceable, Serializable {
    private static final long serialVersionUID = 1L;
    private boolean not;
    private SQLExpr expr;
    private List<SQLExpr> targetList = new ArrayList<SQLExpr>();

    //for ads query hint
    protected SQLCommentHint hint;

    public SQLInListExpr() {
    }

    public SQLInListExpr(SQLExpr expr) {
        this.setExpr(expr);
    }

    public SQLInListExpr(String expr, String... values) {
        this.setExpr(
                SQLUtils.toSQLExpr(expr));

        for (String value : values) {
            targetList.add(new SQLCharExpr(value));
        }
    }

    /** 初始化 SQLInListExpr，保存否定标志。 */
    public SQLInListExpr(SQLExpr expr, boolean not) {
        this.setExpr(expr);
        this.not = not;
    }

    /** 构造 SQLInListExpr 的副本，表达式使用各自的 clone 复制。 */
    public SQLInListExpr clone() {
        SQLInListExpr x = new SQLInListExpr();
        x.not = not;
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        for (SQLExpr e : targetList) {
            SQLExpr e2 = e.clone();
            e2.setParent(x);
            x.targetList.add(e2);
        }
        return x;
    }

    /** 读取否定标志，结果来自当前对象的 not 字段。 */
    public boolean isNot() {
        return this.not;
    }

    /** 更新否定标志，后续读取使用当前字段 not。 */
    public void setNot(boolean not) {
        this.not = not;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return this.expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLInListExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }

        this.expr = expr;
    }

    /** 追加目标节点，并把传入子节点的父引用指向当前 SQLInListExpr，使其能回溯所属语法结构。 */
    public void addTarget(SQLExpr x) {
        x.setParent(this);
        targetList.add(x);
    }

    /** 追加目标节点，并把传入子节点的父引用指向当前 SQLInListExpr，使其能回溯所属语法结构。 */
    public void addTarget(int index, SQLExpr x) {
        x.setParent(this);
        targetList.add(index, x);
    }

    /** 返回对象持有的 targetList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getTargetList() {
        return this.targetList;
    }

    public boolean sortTargetList() {
        if (targetList.size() < 2) {
            return true;
        }

        Class<?> firstClass = targetList.get(0).getClass();
        for (int i = 1; i < targetList.size(); i++) {
            if (targetList.get(i).getClass() != firstClass) {
                return false;
            }
        }

        if (!Comparable.class.isAssignableFrom(firstClass)) {
            return false;
        }

        Collections.sort((List) targetList);
        return true;
    }

    /** 更新 targetList 列表，后续读取使用当前字段 targetList。 */
    public void setTargetList(List<SQLExpr> targetList) {
        this.targetList = targetList;
    }

    /** 将当前 SQLInListExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (expr != null) {
                expr.accept(visitor);
            }

            if (targetList != null) {
                for (SQLExpr item : targetList) {
                    if (item != null) {
                        item.accept(visitor);
                    }
                }
            }
        }

        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表达式、targetList 列表，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (this.expr != null) {
            children.add(this.expr);
        }
        children.addAll(this.targetList);
        return children;
    }

    /** 按表达式、targetList 列表组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((expr == null) ? 0 : expr.hashCode());
        result = prime * result + (not ? 1231 : 1237);
        result = prime * result + ((targetList == null) ? 0 : targetList.hashCode());
        return result;
    }

    /** 比较节点时使用表达式、否定标志、targetList 列表。 */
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
        SQLInListExpr other = (SQLInListExpr) obj;
        if (expr == null) {
            if (other.expr != null) {
                return false;
            }
        } else if (!expr.equals(other.expr)) {
            return false;
        }
        if (not != other.not) {
            return false;
        }
        if (targetList == null) {
            if (other.targetList != null) {
                return false;
            }
        } else if (!targetList.equals(other.targetList)) {
            return false;
        }
        return true;
    }

    public SQLDataType computeDataType() {
        return SQLBooleanExpr.DATA_TYPE;
    }

    /** 按原子节点引用定位可替换项，可更新表达式、父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr(target);
            return true;
        }

        for (int i = targetList.size() - 1; i >= 0; i--) {
            if (targetList.get(i) == expr) {
                if (target == null) {
                    targetList.remove(i);
                } else {
                    targetList.set(i, target);
                    target.setParent(this);
                }
                return true;
            }
        }

        return false;
    }

    /** 取得提示元素对应的 SQLCommentHint 子结构。 */
    public SQLCommentHint getHint() {
        return hint;
    }

    /** 把传入的 SQLCommentHint 直接保存为提示元素。 */
    public void setHint(SQLCommentHint hint) {
        this.hint = hint;
    }
}
