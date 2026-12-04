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
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.Arrays;
import java.util.List;

/** oracle 方言的 TREAT 表达式节点，保存表达式、类型标记、ref。 */
public class OracleTreatExpr extends OracleSQLObjectImpl implements SQLExpr {
    private SQLExpr expr;
    private SQLExpr type;
    private boolean ref;

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 OracleTreatExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 取得类型标记对应的 SQLExpr 子结构。 */
    public SQLExpr getType() {
        return type;
    }

    /** 设置类型标记，并把传入子节点的父引用指向当前 OracleTreatExpr，使其能回溯所属语法结构。 */
    public void setType(SQLExpr type) {
        if (type != null) {
            type.setParent(this);
        }
        this.type = type;
    }

    /** 读取 OracleTreatExpr 上保存的 ref 标志。 */
    public boolean isRef() {
        return ref;
    }

    /** 将 ref 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRef(boolean ref) {
        this.ref = ref;
    }

    /** 将当前 OracleTreatExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问表达式、类型标记，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
            acceptChild(visitor, type);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Arrays.<SQLObject>asList(this.expr, this.type);
    }

    /** 构造 OracleTreatExpr 的副本，表达式、类型标记使用各自的 clone 复制。 */
    public OracleTreatExpr clone() {
        OracleTreatExpr x = new OracleTreatExpr();

        if (expr != null) {
            x.setExpr(expr.clone());
        }

        if (type != null) {
            x.setType(type.clone());
        }

        x.ref = ref;

        return x;
    }
}
