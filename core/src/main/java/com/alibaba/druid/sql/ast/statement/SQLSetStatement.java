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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExpr;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SET 语句节点，保存选项、子项列表、提示列表等。 */
public class SQLSetStatement extends SQLStatementImpl {
    private Option option;

    private List<SQLAssignItem> items = new ArrayList<SQLAssignItem>();

    private List<SQLCommentHint> hints;

    private boolean useSet;

    SQLStatement maridbSetForStatement;

    public SQLSetStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLSetStatement(DbType dbType) {
        super(dbType);
    }

    /** 以 target, value, null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLSetStatement(SQLExpr target, SQLExpr value) {
        this(target, value, null);
    }

    public SQLSetStatement(SQLExpr target, SQLExpr value, DbType dbType) {
        super(dbType);
        SQLAssignItem item = new SQLAssignItem(target, value);
        item.setParent(this);
        this.items.add(item);
    }

    /** 返回 SQLSetStatement 实例，供调用方继续使用。 */
    public static SQLSetStatement plus(SQLName target) {
        SQLExpr value = new SQLBinaryOpExpr(target.clone(), SQLBinaryOperator.Add, new SQLIntegerExpr(1));
        return new SQLSetStatement(target, value);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getItems() {
        return items;
    }

    /** 更新子项列表，后续读取使用当前字段 items。 */
    public void setItems(List<SQLAssignItem> items) {
        this.items = items;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 读取选项，结果来自当前对象的 option 字段。 */
    public Option getOption() {
        return option;
    }

    /** 更新选项，后续读取使用当前字段 option。 */
    public void setOption(Option option) {
        this.option = option;
    }

    /** 读取 SQLSetStatement 上保存的 useSet 标志。 */
    public boolean isUseSet() {
        return useSet;
    }

    /** 将 useSet 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUseSet(boolean useSet) {
        this.useSet = useSet;
    }

    /** 设置，并把传入子节点的父引用指向当前 SQLSetStatement，使其能回溯所属语法结构。 */
    public void set(SQLExpr target, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(target, value);
        assignItem.setParent(this);
        this.items.add(assignItem);
    }

    /** 取得 maridbSetForStatement 对应的 SQLStatement 子结构。 */
    public SQLStatement getMaridbSetForStatement() {
        return maridbSetForStatement;
    }

    /** 把传入的 SQLStatement 直接保存为 maridbSetForStatement。 */
    public void setMaridbSetForStatement(SQLStatement maridbSetForStatement) {
        this.maridbSetForStatement = maridbSetForStatement;
    }

    /** 将当前 SQLSetStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表、提示列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.items);
            acceptChild(visitor, this.hints);
            if (maridbSetForStatement != null) {
                maridbSetForStatement.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    public void output(StringBuilder buf) {
        buf.append("SET ");

        for (int i = 0; i < items.size(); ++i) {
            if (i != 0) {
                buf.append(", ");
            }

            SQLAssignItem item = items.get(i);
            item.output(buf);
        }
    }

    /** 构造 SQLSetStatement 的副本，提示元素使用各自的 clone 复制。 */
    public SQLSetStatement clone() {
        SQLSetStatement x = new SQLSetStatement();
        for (SQLAssignItem item : items) {
            SQLAssignItem item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }
        if (hints != null) {
            for (SQLCommentHint hint : hints) {
                SQLCommentHint h2 = hint.clone();
                h2.setParent(x);
                x.hints.add(h2);
            }
        }
        return x;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List getChildren() {
        return this.items;
    }

    /** 列举通用 SQL 节点的 Option 取值，包括 IDENTITY_INSERT、PASSWORD、GLOBAL 等。 */
    public static enum Option {
        IDENTITY_INSERT,
        PASSWORD, // mysql
        GLOBAL,
        SESSION,
        LOCAL,
        PROJECT
    }
}
