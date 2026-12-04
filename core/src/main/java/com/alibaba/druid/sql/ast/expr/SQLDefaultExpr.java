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

/** 通用 SQL 的 DEFAULT 表达式节点。 */
public class SQLDefaultExpr extends SQLExprImpl implements SQLLiteralExpr {
    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        return o instanceof SQLDefaultExpr;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    /** 将当前 SQLDefaultExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    public String toString() {
        return "DEFAULT";
    }

    /** 构造 SQLDefaultExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLDefaultExpr clone() {
        return new SQLDefaultExpr();
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }
}
