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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 ALL COLUMN 表达式节点，保存 resolvedTableSource、限定名的所属对象、except 等。 */
public final class SQLAllColumnExpr extends SQLExprImpl implements SQLName {
    private transient SQLTableSource resolvedTableSource;

    private SQLExpr owner;
    private List<SQLExpr> except;
    private static final String name = "*";
    private final List<SQLAliasedExpr> replace = new ArrayList<SQLAliasedExpr>();

    public SQLAllColumnExpr() {
    }

    public void output(StringBuilder buf) {
        if (owner != null) {
            owner.output(buf);
            buf.append('.');
        }
        buf.append(name);
    }

    /** 取得限定名的所属对象对应的 SQLExpr 子结构。 */
    public SQLExpr getOwner() {
        return owner;
    }

    /** 设置限定名的所属对象，并把传入子节点的父引用指向当前 SQLAllColumnExpr，使其能回溯所属语法结构。 */
    public void setOwner(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.owner = x;
    }

    /** 返回对象持有的 except 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getExcept() {
        return except;
    }

    /** 返回对象持有的 replace 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAliasedExpr> getReplace() {
        return replace;
    }

    /** 将 except 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setExcept(List<SQLExpr> except) {
        this.except = except;
    }

    /** 将当前 SQLAllColumnExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    public int hashCode() {
        return 0;
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    public boolean equals(Object o) {
        return o instanceof SQLAllColumnExpr;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    @Override
    public String getSimpleName() {
        return name;
    }

    /** 构造 SQLAllColumnExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLAllColumnExpr clone() {
        SQLAllColumnExpr x = new SQLAllColumnExpr();
        x.setOwner(owner);

        x.resolvedTableSource = resolvedTableSource;
        return x;
    }

    @Override
    public long nameHashCode64() {
        return 0;
    }

    @Override
    public long hashCode64() {
        return 0;
    }

    @Override
    public SQLColumnDefinition getResolvedColumn() {
        return null;
    }

    /** 取得 resolvedTableSource 对应的 SQLTableSource 子结构。 */
    public SQLTableSource getResolvedTableSource() {
        return resolvedTableSource;
    }

    /** 把传入的 SQLTableSource 直接保存为 resolvedTableSource。 */
    public void setResolvedTableSource(SQLTableSource resolvedTableSource) {
        this.resolvedTableSource = resolvedTableSource;
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List getChildren() {
        return Collections.emptyList();
    }
}
