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
package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 CYCLE 语法节点，保存 aliases、mark、值等。 */
public class CycleClause extends OracleSQLObjectImpl {
    private final List<SQLExpr> aliases = new ArrayList<SQLExpr>();
    private SQLExpr mark;
    private SQLExpr value;
    private SQLExpr defaultValue;

    /** 取得 mark 对应的 SQLExpr 子结构。 */
    public SQLExpr getMark() {
        return mark;
    }

    /** 设置 mark，并把传入子节点的父引用指向当前 CycleClause，使其能回溯所属语法结构。 */
    public void setMark(SQLExpr mark) {
        if (mark != null) {
            mark.setParent(this);
        }
        this.mark = mark;
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 设置值，并把传入子节点的父引用指向当前 CycleClause，使其能回溯所属语法结构。 */
    public void setValue(SQLExpr value) {
        if (value != null) {
            value.setParent(this);
        }
        this.value = value;
    }

    /** 取得默认值对应的 SQLExpr 子结构。 */
    public SQLExpr getDefaultValue() {
        return defaultValue;
    }

    /** 设置默认值，并把传入子节点的父引用指向当前 CycleClause，使其能回溯所属语法结构。 */
    public void setDefaultValue(SQLExpr defaultValue) {
        if (defaultValue != null) {
            defaultValue.setParent(this);
        }
        this.defaultValue = defaultValue;
    }

    /** 返回对象持有的 aliases 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getAliases() {
        return aliases;
    }

    /** 将当前 CycleClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 aliases、mark、值、默认值，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, aliases);
            acceptChild(visitor, mark);
            acceptChild(visitor, value);
            acceptChild(visitor, defaultValue);
        }
        visitor.endVisit(this);
    }

    /** 构造 CycleClause 的副本，别名、mark、值等使用各自的 clone 复制。 */
    public CycleClause clone() {
        CycleClause x = new CycleClause();

        for (SQLExpr alias : aliases) {
            SQLExpr alias2 = alias.clone();
            alias2.setParent(x);
            x.aliases.add(alias2);
        }

        if (mark != null) {
            setMark(mark.clone());
        }

        if (value != null) {
            setValue(value.clone());
        }

        if (defaultValue != null) {
            setDefaultValue(defaultValue.clone());
        }

        return x;
    }
}
