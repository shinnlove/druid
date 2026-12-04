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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SUBQUERY 表来源节点，保存查询节点、lateral、列清单。 */
public class SQLSubqueryTableSource extends SQLTableSourceImpl {
    protected SQLSelect select;
    protected boolean lateral;
    protected List<SQLName> columns = new ArrayList<SQLName>();

    public SQLSubqueryTableSource() {
    }

    /** 通过父类构造入口传递 alias。 */
    public SQLSubqueryTableSource(String alias) {
        super(alias);
    }

    public SQLSubqueryTableSource(SQLSelect select, String alias) {
        super(alias);
        this.setSelect(select);
    }

    public SQLSubqueryTableSource(SQLSelect select) {
        this.setSelect(select);
    }

    /** 以 new SQLSelect(query) 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLSubqueryTableSource(SQLSelectQuery query) {
        this(new SQLSelect(query));
    }

    /** 以 new SQLSelect(query), alias 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLSubqueryTableSource(SQLSelectQuery query, String alias) {
        this(new SQLSelect(query), alias);
    }

    /** 读取 SQLSubqueryTableSource 上保存的 lateral 标志。 */
    public boolean isLateral() {
        return lateral;
    }

    /** 将 lateral 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLateral(boolean lateral) {
        this.lateral = lateral;
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return this.select;
    }

    /** 设置查询节点，并把传入子节点的父引用指向当前 SQLSubqueryTableSource，使其能回溯所属语法结构。 */
    public void setSelect(SQLSelect x) {
        if (x != null) {
            x.setParent(this);
        }
        this.select = x;
    }

    /** 将当前 SQLSubqueryTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问查询节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.select);
            super.accept0(visitor);
        }
        visitor.endVisit(this);
    }

    public SQLObject resolveColumn(long columnNameHash) {
        if (select != null) {
            SQLSelectQueryBlock queryBlock = select.getQueryBlock();
            if (queryBlock != null) {
                return queryBlock.findSelectItem(columnNameHash);
            }
        }
        return null;
    }

    /** 将当前节点内容复制到目标对象，查询节点、列节点使用各自的 clone 复制。 */
    public void cloneTo(SQLSubqueryTableSource x) {
        x.alias = alias;
        x.lateral = lateral;

        if (select != null) {
            x.select = select.clone();
            x.select.setParent(x);
        }

        for (SQLName column : columns) {
            SQLName c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }
    }

    /** 新建 SQLSubqueryTableSource，交给 cloneTo 复制节点内容后返回。 */
    public SQLSubqueryTableSource clone() {
        SQLSubqueryTableSource x = new SQLSubqueryTableSource();
        cloneTo(x);
        return x;
    }

    public SQLTableSource findTableSourceWithColumn(String columnName) {
        if (select == null) {
            return null;
        }

        SQLSelectQueryBlock queryBlock = select.getFirstQueryBlock();
        if (queryBlock == null) {
            return null;
        }

        if (queryBlock.findSelectItem(columnName) != null) {
            return this;
        }

        return null;
    }

    public SQLTableSource findTableSourceWithColumn(long columnNameHash, String columnName, int option) {
        if (select == null) {
            return null;
        }

        SQLSelectQueryBlock queryBlock = select.getFirstQueryBlock();
        if (queryBlock == null) {
            return null;
        }

        if (queryBlock.findSelectItem(columnNameHash) != null) {
            return this;
        }

        return null;
    }

    /** 比较节点时使用查询节点。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLSubqueryTableSource that = (SQLSubqueryTableSource) o;

        return select != null ? select.equals(that.select) : that.select == null;
    }

    /** 按查询节点组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        return select != null ? select.hashCode() : 0;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLSubqueryTableSource，使其能回溯所属语法结构。 */
    public void addColumn(SQLName column) {
        column.setParent(this);
        this.columns.add(column);
    }

    /** 根据运行时类型分别处理 SQLUnionQuery、SQLSelectQueryBlock，对应分支可在此方法中定位。 */
    public SQLColumnDefinition findColumn(long columnNameHash) {
        SQLSelectQueryBlock queryBlock = select.getFirstQueryBlock();
        if (queryBlock != null) {
            return queryBlock.findColumn(columnNameHash);
        } else {
            if (select.getQuery() instanceof SQLUnionQuery && ((SQLUnionQuery) select.getQuery()).getFirstQueryBlock() instanceof SQLSelectQueryBlock) {
                SQLSelectQueryBlock left = ((SQLUnionQuery) select.getQuery()).getFirstQueryBlock();
                return ((SQLSelectQueryBlock) left).findColumn(columnNameHash);
            }
        }
        return null;
    }

    /** 根据运行时类型分别处理 SQLUnionQuery、SQLSelectQueryBlock，对应分支可在此方法中定位。 */
    public SQLColumnDefinition findColumn(String columnName) {
        SQLSelectQueryBlock queryBlock = select.getFirstQueryBlock();
        if (queryBlock != null) {
            return queryBlock.findColumn(columnName);
        } else {
            if (select.getQuery() instanceof SQLUnionQuery && ((SQLUnionQuery) select.getQuery()).getFirstQueryBlock() instanceof SQLSelectQueryBlock) {
                SQLSelectQueryBlock left = ((SQLUnionQuery) select.getQuery()).getFirstQueryBlock();
                return ((SQLSelectQueryBlock) left).findColumn(columnName);
            }
        }
        return null;
    }

    public static SQLSubqueryTableSource fixParenthesized(SQLSubqueryTableSource rightTableSourceTmp) {
        if (rightTableSourceTmp.getSelect() != null && rightTableSourceTmp.getSelect().getQuery() != null && rightTableSourceTmp.getSelect()
            .getQuery().isParenthesized()) {
            rightTableSourceTmp.getSelect().getQuery().setParenthesized(false);
        }
        return rightTableSourceTmp;
    }
}
