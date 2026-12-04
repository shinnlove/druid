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

import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

import static com.alibaba.druid.sql.visitor.SQLEvalVisitor.EVAL_VALUE_NULL;

/** 通用 SQL 的 NULL 表达式节点。 */
public final class SQLNullExpr extends SQLExprImpl implements SQLLiteralExpr, SQLValuableExpr {
    public SQLNullExpr() {
    }

    /** 初始化 SQLNullExpr，保存父节点。 */
    public SQLNullExpr(SQLObject parent) {
        this.parent = parent;
    }

    /** 由 buf.append 完成当前操作。 */
    public void output(StringBuilder buf) {
        buf.append("NULL");
    }

    /** 将当前 SQLNullExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    public int hashCode() {
        return 0;
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    public boolean equals(Object o) {
        return o instanceof SQLNullExpr;
    }

    /** 返回固定的 EVAL_VALUE_NULL 标识，供调用方区分当前实现。 */
    @Override
    public Object getValue() {
        return EVAL_VALUE_NULL;
    }

    /** 构造 SQLNullExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLNullExpr clone() {
        return new SQLNullExpr();
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List getChildren() {
        return Collections.emptyList();
    }
}
