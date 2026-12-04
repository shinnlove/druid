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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** oracle 方言的 ANALYTIC WINDOWING 语法节点，保存类型标记、表达式。 */
public class OracleAnalyticWindowing extends SQLObjectImpl implements OracleExpr {
    private Type type;
    private SQLExpr expr;

    public OracleAnalyticWindowing() {
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleAnalyticWindowing 交给 OracleASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.expr);
        }
        visitor.endVisit(this);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return this.expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 OracleAnalyticWindowing，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public Type getType() {
        return this.type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(Type type) {
        this.type = type;
    }

    /** 构造 OracleAnalyticWindowing 的副本，表达式使用各自的 clone 复制。 */
    @Override
    public OracleAnalyticWindowing clone() {
        OracleAnalyticWindowing x = new OracleAnalyticWindowing();
        x.type = type;
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        return x;
    }

    /** 列举 oracle 方言节点的 Type 取值，包括 ROWS、RANGE。 */
    public static enum Type {
        ROWS, RANGE;
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.expr);
    }
}
