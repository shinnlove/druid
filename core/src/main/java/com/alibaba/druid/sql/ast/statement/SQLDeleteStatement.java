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
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExpr;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExprGroup;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 DELETE 语句节点，保存 with、表来源、WHERE 筛选条件等。 */
public class SQLDeleteStatement extends SQLStatementImpl implements SQLReplaceable {
    protected SQLWithSubqueryClause with;

    protected SQLTableSource tableSource;
    protected SQLExpr where;
    protected SQLTableSource from;
    protected SQLTableSource using;

    protected boolean only;

    public SQLDeleteStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDeleteStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前节点内容复制到目标对象，h、with、表来源等使用各自的 clone 复制。 */
    protected void cloneTo(SQLDeleteStatement x) {
        if (headHints != null) {
            for (SQLCommentHint h : headHints) {
                SQLCommentHint h2 = h.clone();
                h2.setParent(x);
                x.headHints.add(h2);
            }
        }

        if (with != null) {
            x.setWith(with.clone());
        }

        if (tableSource != null) {
            x.setTableSource(tableSource.clone());
        }
        if (where != null) {
            x.setWhere(where.clone());
        }
        if (from != null) {
            x.setFrom(from.clone());
        }
        if (using != null) {
            x.setUsing(using.clone());
        }
        x.only = only;
    }

    /** 新建 SQLDeleteStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLDeleteStatement clone() {
        SQLDeleteStatement x = new SQLDeleteStatement();
        cloneTo(x);
        return x;
    }

    /** 取得表来源对应的 SQLTableSource 子结构。 */
    public SQLTableSource getTableSource() {
        return tableSource;
    }

    public SQLExprTableSource getExprTableSource() {
        return (SQLExprTableSource) getTableSource();
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(expr)。 */
    public void setTableSource(SQLExpr expr) {
        this.setTableSource(new SQLExprTableSource(expr));
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLDeleteStatement，使其能回溯所属语法结构。 */
    public void setTableSource(SQLTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    /** 根据 SQLExprTableSource、SQLSubqueryTableSource 等节点类型提取名称。 */
    public SQLName getTableName() {
        if (this.tableSource instanceof SQLExprTableSource) {
            SQLExprTableSource exprTableSource = (SQLExprTableSource) this.tableSource;
            return (SQLName) exprTableSource.getExpr();
        }

        if (tableSource instanceof SQLSubqueryTableSource) {
            SQLSelectQuery selectQuery = ((SQLSubqueryTableSource) tableSource).getSelect().getQuery();
            if (selectQuery instanceof SQLSelectQueryBlock) {
                SQLTableSource subQueryTableSource = ((SQLSelectQueryBlock) selectQuery).getFrom();
                if (subQueryTableSource instanceof SQLExprTableSource) {
                    SQLExpr subQueryTableSourceExpr = ((SQLExprTableSource) subQueryTableSource).getExpr();
                    return (SQLName) subQueryTableSourceExpr;
                }
            }
        }

        return null;
    }

    /** 由 this.setTableSource 完成当前操作。 */
    public void setTableName(SQLName tableName) {
        this.setTableSource(new SQLExprTableSource(tableName));
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(name)。 */
    public void setTableName(String name) {
        setTableName(new SQLIdentifierExpr(name));
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 SQLDeleteStatement，使其能回溯所属语法结构。 */
    public void setWhere(SQLExpr where) {
        if (where != null) {
            where.setParent(this);
        }
        this.where = where;
    }

    /** 由 this.tableSource.getAlias 完成返回值计算。 */
    public String getAlias() {
        return this.tableSource.getAlias();
    }

    /** 复用同名重载，实际传入 alias。 */
    public void setAlias(String alias) {
        this.tableSource.setAlias(alias);
    }

    /** 将当前 SQLDeleteStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (with != null) {
                with.accept(visitor);
            }

            if (tableSource != null) {
                tableSource.accept(visitor);
            }

            if (where != null) {
                where.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 with、表来源、WHERE 筛选条件，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (with != null) {
            children.add(with);
        }
        children.add(tableSource);
        if (where != null) {
            children.add(where);
        }
        return children;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLTableSource 子结构。 */
    public SQLTableSource getFrom() {
        return from;
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 SQLDeleteStatement，使其能回溯所属语法结构。 */
    public void setFrom(SQLTableSource from) {
        if (from != null) {
            from.setParent(this);
        }
        this.from = from;
    }

    /** 按原子节点引用定位可替换项，可更新 WHERE 筛选条件。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (where == expr) {
            setWhere(target);
            return true;
        }
        return false;
    }

    /** 读取 SQLDeleteStatement 上保存的 only 标志。 */
    public boolean isOnly() {
        return only;
    }

    /** 将 only 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnly(boolean only) {
        this.only = only;
    }

    /** 取得 USING 子句对应的 SQLTableSource 子结构。 */
    public SQLTableSource getUsing() {
        return using;
    }

    /** 把传入的 SQLTableSource 直接保存为 USING 子句。 */
    public void setUsing(SQLTableSource using) {
        this.using = using;
    }

    /** 取得 with 对应的 SQLWithSubqueryClause 子结构。 */
    public SQLWithSubqueryClause getWith() {
        return with;
    }

    /** 设置 with，并把传入子节点的父引用指向当前 SQLDeleteStatement，使其能回溯所属语法结构。 */
    public void setWith(SQLWithSubqueryClause with) {
        if (with != null) {
            with.setParent(this);
        }
        this.with = with;
    }

    /** 本类 addWhere 会调用此方法，处理其中的 addCondition 步骤。 */
    public void addCondition(String conditionSql) {
        if (conditionSql == null || conditionSql.length() == 0) {
            return;
        }

        SQLExpr condition = SQLUtils.toSQLExpr(conditionSql, dbType);
        addCondition(condition);
    }

    /** 本类 addWhere 会调用此方法，处理其中的 addCondition 步骤。 */
    public void addCondition(SQLExpr expr) {
        if (expr == null) {
            return;
        }

        this.setWhere(SQLBinaryOpExpr.and(where, expr));
    }

    public boolean removeCondition(String conditionSql) {
        if (conditionSql == null || conditionSql.length() == 0) {
            return false;
        }

        SQLExpr condition = SQLUtils.toSQLExpr(conditionSql, dbType);

        return removeCondition(condition);
    }

    /** 根据运行时类型分别处理 SQLBinaryOpExprGroup、SQLBinaryOpExpr，对应分支可在此方法中定位。 */
    public boolean removeCondition(SQLExpr condition) {
        if (condition == null) {
            return false;
        }

        if (where instanceof SQLBinaryOpExprGroup) {
            SQLBinaryOpExprGroup group = (SQLBinaryOpExprGroup) where;

            int removedCount = 0;
            List<SQLExpr> items = group.getItems();
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).equals(condition)) {
                    items.remove(i);
                    removedCount++;
                }
            }
            if (items.isEmpty()) {
                where = null;
            }

            return removedCount > 0;
        }

        if (where instanceof SQLBinaryOpExpr) {
            SQLBinaryOpExpr binaryOpWhere = (SQLBinaryOpExpr) where;
            SQLBinaryOperator operator = binaryOpWhere.getOperator();
            if (operator == SQLBinaryOperator.BooleanAnd || operator == SQLBinaryOperator.BooleanOr) {
                List<SQLExpr> items = SQLBinaryOpExpr.split(binaryOpWhere);

                int removedCount = 0;
                for (int i = items.size() - 1; i >= 0; i--) {
                    SQLExpr item = items.get(i);
                    if (item.equals(condition)) {
                        if (SQLUtils.replaceInParent(item, null)) {
                            removedCount++;
                        }
                    }
                }

                return removedCount > 0;
            }
        }

        if (condition.equals(where)) {
            where = null;
            return true;
        }

        return false;
    }

    public boolean addWhere(SQLExpr where) {
        if (where == null) {
            return false;
        }

        this.addCondition(where);

        return true;
    }
}
