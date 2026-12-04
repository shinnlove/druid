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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.Collections;
import java.util.List;

/** oracle 方言的 ARGUMENT 表达式节点，保存 argumentName、值。 */
public class OracleArgumentExpr extends OracleSQLObjectImpl implements SQLExpr, SQLReplaceable {
    private String argumentName;
    private SQLExpr value;

    public OracleArgumentExpr() {
    }

    /** 初始化 OracleArgumentExpr，保存 argumentName。 */
    public OracleArgumentExpr(String argumentName, SQLExpr value) {
        this.argumentName = argumentName;
        setValue(value);
    }

    /** 返回 argumentName 字段，同一属性也由 OracleArgumentExpr 访问。 */
    public String getArgumentName() {
        return argumentName;
    }

    /** 更新 argumentName，同一字段也在 OracleArgumentExpr 中使用。 */
    public void setArgumentName(String argumentName) {
        this.argumentName = argumentName;
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 设置值，并把传入子节点的父引用指向当前 OracleArgumentExpr，使其能回溯所属语法结构。 */
    public void setValue(SQLExpr value) {
        if (value != null) {
            value.setParent(this);
        }
        this.value = value;
    }

    /** 将当前 OracleArgumentExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问值，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, value);
        }
        visitor.endVisit(this);
    }

    /** 构造 OracleArgumentExpr 的副本，值使用各自的 clone 复制。 */
    @Override
    public OracleArgumentExpr clone() {
        OracleArgumentExpr x = new OracleArgumentExpr();
        x.argumentName = argumentName;

        if (value != null) {
            x.setValue(value.clone());
        }

        return x;
    }

    /** 按原子节点引用定位可替换项，可更新值。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (value == expr) {
            setValue(target);
            return true;
        }
        return false;
    }

    /** 以子节点列表形式暴露值，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.value);
    }

}
