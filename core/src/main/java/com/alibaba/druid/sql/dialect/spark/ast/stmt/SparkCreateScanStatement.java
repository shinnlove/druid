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
package com.alibaba.druid.sql.dialect.spark.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.spark.visitor.SparkASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** spark 方言的 CREATE SCAN 语句节点，保存名称节点、ON 条件、USING 子句等。 */
public class SparkCreateScanStatement extends SQLStatementImpl implements SQLCreateStatement {
    private SQLName name;
    private SQLExprTableSource on;
    protected SQLExpr using;
    protected List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();

    /** 构造时将 spark 方言传给父类作为解析或输出上下文。 */
    public SparkCreateScanStatement() {
        super(DbType.spark);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SparkCreateScanStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 ON 条件对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getOn() {
        return on;
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SparkCreateScanStatement，使其能回溯所属语法结构。 */
    public void setOn(SQLExprTableSource on) {
        if (on != null) {
            on.setParent(this);
        }
        this.on = on;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(on)。 */
    public void setOn(SQLName on) {
        this.setOn(new SQLExprTableSource(on));
    }

    /** 取得 USING 子句对应的 SQLExpr 子结构。 */
    public SQLExpr getUsing() {
        return using;
    }

    /** 设置 USING 子句，并把传入子节点的父引用指向当前 SparkCreateScanStatement，使其能回溯所属语法结构。 */
    public void setUsing(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.using = x;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SparkCreateScanStatement，使其能回溯所属语法结构。 */
    public void addOption(SQLAssignItem item) {
        item.setParent(this);
        this.options.add(item);
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SparkCreateScanStatement，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        assignItem.setParent(this);
        addOption(assignItem);
    }

    /** 将通用访问器分派到 SparkASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof SparkASTVisitor) {
            accept0((SparkASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 SparkCreateScanStatement 交给 SparkASTVisitor。访问器要求继续时，依次访问名称节点、ON 条件，最后回调 endVisit。 */
    public void accept0(SparkASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, on);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点、ON 条件，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        if (this.on != null) {
            children.add(on);
        }
        return children;
    }
}
