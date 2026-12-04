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
package com.alibaba.druid.sql.dialect.oracle.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 IS OF TYPE 表达式节点，保存表达式、types。 */
public class OracleIsOfTypeExpr extends SQLExprImpl implements OracleExpr, SQLReplaceable {
    private SQLExpr expr;
    private List<SQLExpr> types = new ArrayList<SQLExpr>();

    /** 比较节点时使用表达式、types。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        OracleIsOfTypeExpr that = (OracleIsOfTypeExpr) o;

        if (expr != null ? !expr.equals(that.expr) : that.expr != null) {
            return false;
        }
        return types != null ? types.equals(that.types) : that.types == null;
    }

    /** 按表达式、types 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = expr != null ? expr.hashCode() : 0;
        result = 31 * result + (types != null ? types.hashCode() : 0);
        return result;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleIsOfTypeExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问表达式、types，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
            acceptChild(visitor, types);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新表达式、父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr(target);
            return true;
        }

        for (int i = 0; i < types.size(); i++) {
            if (types.get(i) == expr) {
                target.setParent(this);
                types.set(i, target);
                return true;
            }
        }

        return false;
    }

    /** 构造 OracleIsOfTypeExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public SQLExpr clone() {
        OracleIsOfTypeExpr x = new OracleIsOfTypeExpr();
        if (expr != null) {
            x.setExpr(expr);
        }
        return null;
    }

    /** 以子节点列表形式暴露表达式、types，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List children = new ArrayList<SQLExpr>();
        if (expr != null) {
            children.add(expr);
        }
        children.addAll(types);
        return children;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 OracleIsOfTypeExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 返回对象持有的 types 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getTypes() {
        return types;
    }
}
