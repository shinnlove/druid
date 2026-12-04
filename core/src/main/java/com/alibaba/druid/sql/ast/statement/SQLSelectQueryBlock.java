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
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.dialect.odps.ast.OdpsUDTFSQLSelectItem;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitorAdapter;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/** 通用 SQL 的 SELECT QUERY BLOCK 语法节点，保存 with、distionOption、投影列清单等。 */
public class SQLSelectQueryBlock extends SQLSelectQueryBase implements SQLReplaceable, SQLDbTypedObject {
    // for bigquery
    protected SQLWithSubqueryClause with;

    protected int distionOption;
    protected final List<SQLSelectItem> selectList = new ArrayList<SQLSelectItem>();

    protected SQLTableSource from;
    protected List<String> commentsAfterFrom;

    protected SQLExprTableSource into;
    protected SQLExpr where;

    // for oracle & oceanbase
    protected SQLExpr startWith;
    protected SQLExpr connectBy;
    protected boolean prior;
    protected boolean noCycle;
    protected SQLOrderBy orderBySiblings;

    protected SQLSelectGroupByClause groupBy;
    protected List<SQLWindow> windows;
    protected SQLExpr qualify;
    protected SQLOrderBy orderBy;
    protected boolean forUpdate;
    protected boolean noWait;
    protected boolean skipLocked;
    protected boolean forShare;
    protected SQLExpr waitTime;
    protected SQLLimit limit;

    // for oracle
    protected List<SQLExpr> forUpdateOf;
    protected List<SQLSelectOrderByItem> distributeBy;
    protected List<SQLSelectOrderByItem> sortBy;
    protected List<SQLSelectOrderByItem> clusterBy;

    protected String cachedSelectList; // optimized for SelectListCache
    protected long cachedSelectListHash; // optimized for SelectListCache

    protected DbType dbType;
    protected List<SQLCommentHint> hints;

    public SQLSelectQueryBlock() {
    }

    /** 初始化 SQLSelectQueryBlock，保存数据库方言。 */
    public SQLSelectQueryBlock(DbType dbType) {
        this.dbType = dbType;
    }

    /** 取得 INTO 目标对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getInto() {
        return into;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(into)。 */
    public void setInto(SQLExpr into) {
        this.setInto(new SQLExprTableSource(into));
    }

    /** 设置 INTO 目标，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setInto(SQLExprTableSource into) {
        if (into != null) {
            into.setParent(this);
        }
        this.into = into;
    }

    /** 取得 GROUP BY 分组子句对应的 SQLSelectGroupByClause 子结构。 */
    public SQLSelectGroupByClause getGroupBy() {
        return this.groupBy;
    }

    /** 设置 GROUP BY 分组子句，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setGroupBy(SQLSelectGroupByClause x) {
        if (x != null) {
            x.setParent(this);
        }
        this.groupBy = x;
    }

    /** 返回对象持有的 windows 集合，调用方取得的是同一个容器引用。 */
    public List<SQLWindow> getWindows() {
        return windows;
    }

    /** 追加 window，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addWindow(SQLWindow x) {
        if (x != null) {
            x.setParent(this);
        }
        if (windows == null) {
            windows = new ArrayList<SQLWindow>(4);
        }
        this.windows.add(x);
    }

    /** 取得 qualify 对应的 SQLExpr 子结构。 */
    public SQLExpr getQualify() {
        return qualify;
    }

    /** 设置 qualify，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setQualify(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.qualify = x;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return this.where;
    }

    /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.where = x;
    }

    /** 追加 WHERE 筛选条件，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addWhere(SQLExpr condition) {
        if (condition == null) {
            return;
        }

        if (where == null) {
            condition.setParent(this);
            where = condition;
            return;
        }

        List<SQLExpr> items = SQLBinaryOpExpr.split(where, SQLBinaryOperator.BooleanAnd);
        for (SQLExpr item : items) {
            if (condition.equals(item)) {
                return;
            }

            if (condition instanceof SQLInListExpr) {
                SQLInListExpr inListExpr = (SQLInListExpr) condition;

                if (item instanceof SQLBinaryOpExpr) {
                    SQLBinaryOpExpr binaryOpItem = (SQLBinaryOpExpr) item;
                    SQLExpr left = binaryOpItem.getLeft();
                    SQLExpr right = binaryOpItem.getRight();
                    if (inListExpr.getExpr().equals(left)
                            && binaryOpItem.getOperator() == SQLBinaryOperator.Equality
                            && !(right instanceof SQLNullExpr)
                    ) {
                        if (inListExpr.getTargetList().contains(right)) {
                            return;
                        }

                        SQLUtils.replaceInParent(item, new SQLBooleanExpr(false));
                        return;
                    }
                } else {
                    if (item instanceof SQLInListExpr) {
                        SQLInListExpr inListItem = (SQLInListExpr) item;
                        if (inListExpr.getExpr().equals(inListItem.getExpr())) {
                            TreeSet<SQLExpr> set = new TreeSet<SQLExpr>();
                            for (SQLExpr itemItem : inListItem.getTargetList()) {
                                set.add(itemItem);
                            }

                            List<SQLExpr> andList = new ArrayList<SQLExpr>();
                            for (SQLExpr exprItem : inListExpr.getTargetList()) {
                                if (set.contains(exprItem)) {
                                    andList.add(exprItem.clone());
                                }
                            }

                            if (andList.isEmpty()) {
                                SQLUtils.replaceInParent(item, new SQLBooleanExpr(false));
                                return;
                            }

                            inListItem.getTargetList().clear();
                            for (SQLExpr val : andList) {
                                inListItem.addTarget(val);
                            }
                            return;
                        }
                    }
                }
            }
        }

        where = SQLBinaryOpExpr.and(this.where, condition);
        where.setParent(this);
    }

    /** 追加 whereForDynamicFilter，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addWhereForDynamicFilter(SQLExpr condition) {
        if (condition == null) {
            return;
        }

        if (where == null) {
            condition.setParent(this);
            where = condition;
            return;
        }

        if ((where instanceof SQLBinaryOpExpr
                || where instanceof SQLBinaryOpExprGroup)) {
            List<SQLExpr> items = SQLBinaryOpExpr.split(where, SQLBinaryOperator.BooleanAnd);
            for (SQLExpr item : items) {
                if (condition.equals(item)) {
                    return;
                }

                if (condition instanceof SQLInListExpr) {
                    SQLInListExpr inListExpr = (SQLInListExpr) condition;

                    if (item instanceof SQLBinaryOpExpr) {
                        SQLBinaryOpExpr binaryOpItem = (SQLBinaryOpExpr) item;
                        SQLExpr left = binaryOpItem.getLeft();
                        SQLExpr right = binaryOpItem.getRight();
                        if (inListExpr.getExpr().equals(left)) {
                            if (inListExpr.getTargetList().contains(right)) {
                                replace(item, inListExpr);
                            } else {
                                SQLInListExpr inListExpr2 = inListExpr.clone();
                                inListExpr2.addTarget(right.clone());
                                replace(item, inListExpr2);
                            }
                            return;
                        }
                    } else {
                        if (item instanceof SQLInListExpr) {
                            SQLInListExpr inListItem = (SQLInListExpr) item;
                            if (inListExpr.getExpr().equals(inListItem.getExpr())) {
                                TreeSet<SQLExpr> set = new TreeSet<SQLExpr>();
                                for (SQLExpr itemItem : inListItem.getTargetList()) {
                                    set.add(itemItem);
                                }
                                for (SQLExpr exprItem : inListExpr.getTargetList()) {
                                    if (!set.contains(exprItem)) {
                                        inListItem.addTarget(exprItem.clone());
                                    }
                                }
                                return;
                            }
                        }
                    }
                }
            }
        }

        where = SQLBinaryOpExpr.and(this.where, condition);
        where.setParent(this);

    }

    public void whereOr(SQLExpr condition) {
        if (condition == null) {
            return;
        }

        if (where == null) {
            condition.setParent(this);
            where = condition;
        } else if (SQLBinaryOpExpr.isOr(where) || SQLBinaryOpExpr.isOr(condition)) {
            SQLBinaryOpExprGroup group = new SQLBinaryOpExprGroup(SQLBinaryOperator.BooleanOr, dbType);
            group.add(where);
            group.add(condition);
            group.setParent(this);
            where = group;
        } else {
            where = SQLBinaryOpExpr.or(where, condition);
            where.setParent(this);
        }
    }

    public void addHaving(SQLExpr condition) {
        if (condition == null) {
            return;
        }

        if (groupBy == null) {
            groupBy = new SQLSelectGroupByClause();
        }

        groupBy.addHaving(condition);
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy orderBy) {
        if (orderBy != null) {
            orderBy.setParent(this);
        }

        this.orderBy = orderBy;
    }

    public void addOrderBy(SQLOrderBy orderBy) {
        if (orderBy == null) {
            return;
        }

        if (this.orderBy == null) {
            setOrderBy(orderBy);
            return;
        }

        for (SQLSelectOrderByItem item : orderBy.getItems()) {
            this.orderBy.addItem(item.clone());
        }
    }

    /** 追加 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addOrderBy(SQLSelectOrderByItem orderByItem) {
        if (orderByItem == null) {
            return;
        }

        if (this.orderBy == null) {
            orderBy = new SQLOrderBy();
            orderBy.setParent(this);
        }

        orderBy.addItem(orderByItem);
    }

    /** 根据运行时类型分别处理 SQLIntegerExpr，对应分支可在此方法中定位。 */
    public boolean containsOrderBy(SQLSelectOrderByItem orderByItem) {
        if (orderByItem == null || this.orderBy == null) {
            return false;
        }

        if (this.orderBy.getItems().contains(orderByItem)) {
            return true;
        }

        SQLExpr expr = orderByItem.getExpr();

        int index = 0;
        for (int i = 0; i < selectList.size(); i++) {
            SQLSelectItem selectItem = selectList.get(i);
            if (selectItem.getExpr().equals(expr)) {
                index = i + 1;
                break;
            }
        }

        if (index > 0) {
            for (SQLSelectOrderByItem selectOrderByItem : orderBy.getItems()) {
                final SQLExpr orderByItemExpr = selectOrderByItem.getExpr();
                if (orderByItemExpr instanceof SQLIntegerExpr && ((SQLIntegerExpr) orderByItemExpr).getNumber().intValue() == index) {
                    return true;
                }
            }
        }

        return false;
    }

    public void addOrderBy(SQLExpr orderBy, SQLOrderingSpecification type) {
        if (orderBy == null) {
            return;
        }

        if (this.orderBy == null) {
            setOrderBy(new SQLOrderBy(orderBy, type));
            return;
        }

        this.orderBy.addItem(orderBy, type);
    }

    public void addOrderBy(SQLExpr orderBy) {
        if (orderBy == null) {
            return;
        }

        if (this.orderBy == null) {
            setOrderBy(new SQLOrderBy(orderBy));
            return;
        }

        this.orderBy.addItem(orderBy);
    }

    /** 取得 orderBySiblings 对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBySiblings() {
        return orderBySiblings;
    }

    /** 设置 orderBySiblings，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setOrderBySiblings(SQLOrderBy orderBySiblings) {
        if (orderBySiblings != null) {
            orderBySiblings.setParent(this);
        }
        this.orderBySiblings = orderBySiblings;
    }

    /** 读取保存在 this.distionOption 的 int 值。 */
    public int getDistionOption() {
        return this.distionOption;
    }

    /** 更新 distionOption，同一字段也在 setDistinct、isDistinct 中使用。 */
    public void setDistionOption(int distionOption) {
        this.distionOption = distionOption;
    }

    public void setDistinct() {
        this.distionOption = SQLSetQuantifier.DISTINCT;
    }

    /** 以 this.distionOption 等于 SQLSetQuantifier.DISTINCT 为成立条件。 */
    public boolean isDistinct() {
        return this.distionOption == SQLSetQuantifier.DISTINCT;
    }

    public void setDistinct(boolean distinct) {
        if (distinct) {
            this.distionOption = SQLSetQuantifier.DISTINCT;
        } else {
            if (this.distionOption == SQLSetQuantifier.DISTINCT) {
                this.distionOption = 0;
            }
        }
    }

    /** 返回对象持有的 selectList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectItem> getSelectList() {
        return this.selectList;
    }

    /** 由 this.selectList.get 完成返回值计算。 */
    public SQLSelectItem getSelectItem(int i) {
        return this.selectList.get(i);
    }

    /** 追加 selectItem，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addSelectItem(SQLSelectItem item) {
        this.selectList.add(item);
        item.setParent(this);
    }

    public SQLSelectItem addSelectItem(SQLExpr expr) {
        SQLSelectItem item = new SQLSelectItem(expr);
        this.addSelectItem(item);
        return item;
    }

    public void addSelectItem(String selectItemExpr, String alias) {
        SQLExpr expr = SQLUtils.toSQLExpr(selectItemExpr, dbType);
        this.addSelectItem(new SQLSelectItem(expr, alias));
    }

    /** 复用同名重载，实际传入 new SQLSelectItem(expr, alias)。 */
    public void addSelectItem(SQLExpr expr, String alias) {
        this.addSelectItem(new SQLSelectItem(expr, alias));
    }

    /** 通用 SQL 的 AGGREGATION STAT VISITOR 语法节点，保存 aggregation。 */
    private static class AggregationStatVisitor extends SQLASTVisitorAdapter {
        private boolean aggregation;

        /** 处理 SQLAggregateExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
        public boolean visit(SQLAggregateExpr x) {
            aggregation = true;
            return false;
        }
    }

    public boolean hasSelectAggregation() {
        AggregationStatVisitor v = new AggregationStatVisitor();
        for (SQLSelectItem item : selectList) {
            SQLExpr expr = item.getExpr();
            expr.accept(v);
        }
        return v.aggregation;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLTableSource 子结构。 */
    public SQLTableSource getFrom() {
        return this.from;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(from)。 */
    public void setFrom(SQLExpr from) {
        setFrom(new SQLExprTableSource(from));
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setFrom(SQLTableSource from) {
        if (from != null) {
            from.setParent(this);
        }
        this.from = from;
    }
    public void setFrom(SQLSelectQueryBlock queryBlock, String alias) {
        if (queryBlock == null) {
            this.from = null;
            return;
        }

        this.setFrom(new SQLSelect(queryBlock), alias);
    }

    /** 返回对象持有的 commentsAfterFrom 集合，调用方取得的是同一个容器引用。 */
    public List<String> getCommentsAfterFrom() {
        return commentsAfterFrom;
    }

    /** 将 commentsAfterFrom 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setCommentsAfterFrom(List<String> commentsAfterFrom) {
        this.commentsAfterFrom = commentsAfterFrom;
    }

    public void setFrom(SQLSelect select, String alias) {
        if (select == null) {
            this.from = null;
            return;
        }

        SQLSubqueryTableSource from = new SQLSubqueryTableSource(select);
        from.setAlias(alias);
        this.setFrom(from);
    }

    public void setFrom(String tableName, String alias) {
        SQLExprTableSource from;
        if (tableName == null || tableName.length() == 0) {
            from = null;
        } else {
            SQLExpr expr = SQLUtils.toSQLExpr(tableName);
            from = new SQLExprTableSource(expr, alias);
        }
        this.setFrom(from);
    }

    /** 读取 SQLSelectQueryBlock 上保存的 forUpdate 标志。 */
    public boolean isForUpdate() {
        return forUpdate;
    }

    /** 将 forUpdate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForUpdate(boolean forUpdate) {
        this.forUpdate = forUpdate;
    }

    /** 读取 SQLSelectQueryBlock 上保存的 noWait 标志。 */
    public boolean isNoWait() {
        return noWait;
    }

    /** 将 noWait 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoWait(boolean noWait) {
        this.noWait = noWait;
    }

    /** 读取 SQLSelectQueryBlock 上保存的 skipLocked 标志。 */
    public boolean isSkipLocked() {
        return skipLocked;
    }

    /** 将 skipLocked 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSkipLocked(boolean skipLocked) {
        this.skipLocked = skipLocked;
    }

    /** 读取 SQLSelectQueryBlock 上保存的 forShare 标志。 */
    public boolean isForShare() {
        return forShare;
    }

    /** 将 forShare 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForShare(boolean forShare) {
        this.forShare = forShare;
    }

    /** 取得 waitTime 对应的 SQLExpr 子结构。 */
    public SQLExpr getWaitTime() {
        return waitTime;
    }

    /** 设置 waitTime，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setWaitTime(SQLExpr waitTime) {
        if (waitTime != null) {
            waitTime.setParent(this);
        }
        this.waitTime = waitTime;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 设置 LIMIT 结果集范围，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setLimit(SQLLimit limit) {
        if (limit != null) {
            limit.setParent(this);
        }
        this.limit = limit;
    }

    public void mergeLimit(SQLLimit limit) {
        if (this.limit == null) {
            this.limit = limit.clone();
            return;
        }

        this.limit.merge(limit);
    }

    public SQLExpr getFirst() {
        if (limit == null) {
            return null;
        }

        return limit.getRowCount();
    }

    public void setFirst(SQLExpr first) {
        if (limit == null) {
            limit = new SQLLimit();
        }
        this.limit.setRowCount(first);
    }

    public SQLExpr getOffset() {
        if (limit == null) {
            return null;
        }

        return limit.getOffset();
    }

    public void setOffset(SQLExpr offset) {
        if (limit == null) {
            limit = new SQLLimit();
        }
        this.limit.setOffset(offset);
    }

    /** 读取 SQLSelectQueryBlock 上保存的 prior 标志。 */
    public boolean isPrior() {
        return prior;
    }

    /** 将 prior 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPrior(boolean prior) {
        this.prior = prior;
    }

    /** 取得 startWith 对应的 SQLExpr 子结构。 */
    public SQLExpr getStartWith() {
        return this.startWith;
    }

    /** 设置 startWith，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setStartWith(SQLExpr startWith) {
        if (startWith != null) {
            startWith.setParent(this);
        }
        this.startWith = startWith;
    }

    /** 取得 connectBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getConnectBy() {
        return this.connectBy;
    }

    /** 设置 connectBy，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setConnectBy(SQLExpr connectBy) {
        if (connectBy != null) {
            connectBy.setParent(this);
        }
        this.connectBy = connectBy;
    }

    /** 读取 SQLSelectQueryBlock 上保存的 noCycle 标志。 */
    public boolean isNoCycle() {
        return this.noCycle;
    }

    /** 将 noCycle 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoCycle(boolean noCycle) {
        this.noCycle = noCycle;
    }

    public List<SQLSelectOrderByItem> getDistributeBy() {
        if (distributeBy == null) {
            distributeBy = new ArrayList<SQLSelectOrderByItem>();
        }

        return distributeBy;
    }

    /** 返回对象持有的 distributeBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getDistributeByDirect() {
        return distributeBy;
    }

    /** 追加 distributeBy，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addDistributeBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        } else {
            return;
        }

        if (distributeBy == null) {
            distributeBy = new ArrayList<SQLSelectOrderByItem>();
        }
        distributeBy.add(new SQLSelectOrderByItem(x));
    }

    /** 追加 distributeBy，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addDistributeBy(SQLSelectOrderByItem item) {
        if (distributeBy == null) {
            distributeBy = new ArrayList<SQLSelectOrderByItem>();
        }
        if (item != null) {
            item.setParent(this);
        }
        this.distributeBy.add(item);
    }

    public List<SQLSelectOrderByItem> getSortBy() {
        if (sortBy == null) {
            sortBy = new ArrayList<SQLSelectOrderByItem>();
        }
        return sortBy;
    }

    /** 返回对象持有的 sortBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getSortByDirect() {
        return sortBy;
    }

    /** 追加 sortBy，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addSortBy(SQLSelectOrderByItem item) {
        if (sortBy == null) {
            sortBy = new ArrayList<SQLSelectOrderByItem>();
        }
        if (item != null) {
            item.setParent(this);
        }
        this.sortBy.add(item);
    }

    /** 将当前 SQLSelectQueryBlock 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor);
        }
        visitor.endVisit(this);
    }

    /** 本类 accept0 会调用此方法，处理其中的 acceptChild 步骤。 */
    protected void acceptChild(SQLASTVisitor v) {
        if (with != null) {
            with.accept(v);
        }

        for (int i = 0; i < this.selectList.size(); i++) {
            SQLSelectItem item = this.selectList.get(i);
            if (item != null) {
                item.accept(v);
            }
        }

        if (this.from != null) {
            this.from.accept(v);
        }

        if (this.windows != null) {
            for (int i = 0; i < windows.size(); i++) {
                SQLWindow item = windows.get(i);
                item.accept(v);
            }
        }

        if (this.into != null) {
            this.into.accept(v);
        }

        if (this.where != null) {
            this.where.accept(v);
        }

        if (this.startWith != null) {
            this.startWith.accept(v);
        }

        if (this.connectBy != null) {
            this.connectBy.accept(v);
        }

        if (this.groupBy != null) {
            this.groupBy.accept(v);
        }

        if (this.qualify != null) {
            this.qualify.accept(v);
        }

        if (this.orderBy != null) {
            this.orderBy.accept(v);
        }

        if (this.distributeBy != null) {
            for (int i = 0; i < distributeBy.size(); i++) {
                SQLSelectOrderByItem item = distributeBy.get(i);
                item.accept(v);
            }
        }

        if (this.sortBy != null) {
            for (int i = 0; i < sortBy.size(); i++) {
                SQLSelectOrderByItem item = sortBy.get(i);
                item.accept(v);
            }
        }

        if (this.waitTime != null) {
            this.waitTime.accept(v);
        }

        if (this.limit != null) {
            this.limit.accept(v);
        }
    }

    /** 比较节点时使用 distionOption、prior、noCycle 等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLSelectQueryBlock that = (SQLSelectQueryBlock) o;

        if (distionOption != that.distionOption) {
            return false;
        }
        if (prior != that.prior) {
            return false;
        }
        if (noCycle != that.noCycle) {
            return false;
        }
        if (parenthesized != that.parenthesized) {
            return false;
        }
        if (forUpdate != that.forUpdate) {
            return false;
        }
        if (noWait != that.noWait) {
            return false;
        }
        if (cachedSelectListHash != that.cachedSelectListHash) {
            return false;
        }
        if (selectList != null ? !selectList.equals(that.selectList) : that.selectList != null) {
            return false;
        }
        if (from != null ? !from.equals(that.from) : that.from != null) {
            return false;
        }
        if (into != null ? !into.equals(that.into) : that.into != null) {
            return false;
        }
        if (where != null ? !where.equals(that.where) : that.where != null) {
            return false;
        }
        if (startWith != null ? !startWith.equals(that.startWith) : that.startWith != null) {
            return false;
        }
        if (connectBy != null ? !connectBy.equals(that.connectBy) : that.connectBy != null) {
            return false;
        }
        if (orderBySiblings != null ? !orderBySiblings.equals(that.orderBySiblings) : that.orderBySiblings != null) {
            return false;
        }
        if (groupBy != null ? !groupBy.equals(that.groupBy) : that.groupBy != null) {
            return false;
        }
        if (orderBy != null ? !orderBy.equals(that.orderBy) : that.orderBy != null) {
            return false;
        }
        if (waitTime != null ? !waitTime.equals(that.waitTime) : that.waitTime != null) {
            return false;
        }
        if (limit != null ? !limit.equals(that.limit) : that.limit != null) {
            return false;
        }
        if (forUpdateOf != null ? !forUpdateOf.equals(that.forUpdateOf) : that.forUpdateOf != null) {
            return false;
        }
        if (distributeBy != null ? !distributeBy.equals(that.distributeBy) : that.distributeBy != null) {
            return false;
        }
        if (sortBy != null ? !sortBy.equals(that.sortBy) : that.sortBy != null) {
            return false;
        }
        if (cachedSelectList != null ? !cachedSelectList.equals(that.cachedSelectList) : that.cachedSelectList != null) {
            return false;
        }
        if (dbType != that.dbType) {
            return false;
        }
        return hints != null ? hints.equals(that.hints) : that.hints == null;
    }

    /** 按投影列清单、FROM 子句中的数据来源、INTO 目标等组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = distionOption;
        result = 31 * result + (selectList != null ? selectList.hashCode() : 0);
        result = 31 * result + (from != null ? from.hashCode() : 0);
        result = 31 * result + (into != null ? into.hashCode() : 0);
        result = 31 * result + (where != null ? where.hashCode() : 0);
        result = 31 * result + (startWith != null ? startWith.hashCode() : 0);
        result = 31 * result + (connectBy != null ? connectBy.hashCode() : 0);
        result = 31 * result + (prior ? 1 : 0);
        result = 31 * result + (noCycle ? 1 : 0);
        result = 31 * result + (orderBySiblings != null ? orderBySiblings.hashCode() : 0);
        result = 31 * result + (groupBy != null ? groupBy.hashCode() : 0);
        result = 31 * result + (orderBy != null ? orderBy.hashCode() : 0);
        result = 31 * result + (parenthesized ? 1 : 0);
        result = 31 * result + (forUpdate ? 1 : 0);
        result = 31 * result + (noWait ? 1 : 0);
        result = 31 * result + (waitTime != null ? waitTime.hashCode() : 0);
        result = 31 * result + (limit != null ? limit.hashCode() : 0);
        result = 31 * result + (forUpdateOf != null ? forUpdateOf.hashCode() : 0);
        result = 31 * result + (distributeBy != null ? distributeBy.hashCode() : 0);
        result = 31 * result + (sortBy != null ? sortBy.hashCode() : 0);
        result = 31 * result + (cachedSelectList != null ? cachedSelectList.hashCode() : 0);
        result = 31 * result + (int) (cachedSelectListHash ^ (cachedSelectListHash >>> 32));
        result = 31 * result + (dbType != null ? dbType.hashCode() : 0);
        result = 31 * result + (hints != null ? hints.hashCode() : 0);
        return result;
    }

    public boolean equalsForMergeJoin(SQLSelectQueryBlock that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }

        if (into != null || limit != null || groupBy != null) {
            return false;
        }

        if (distionOption != that.distionOption) {
            return false;
        }
        if (prior != that.prior) {
            return false;
        }
        if (noCycle != that.noCycle) {
            return false;
        }
        if (parenthesized != that.parenthesized) {
            return false;
        }
        if (forUpdate != that.forUpdate) {
            return false;
        }
        if (noWait != that.noWait) {
            return false;
        }
        if (cachedSelectListHash != that.cachedSelectListHash) {
            return false;
        }
        if (selectList != null ? !selectList.equals(that.selectList) : that.selectList != null) {
            return false;
        }
        if (from != null ? !from.equals(that.from) : that.from != null) {
            return false;
        }
        if (into != null ? !into.equals(that.into) : that.into != null) {
            return false;
        }
//        if (where != null ? !where.equals(that.where) : that.where != null) return false;
        if (startWith != null ? !startWith.equals(that.startWith) : that.startWith != null) {
            return false;
        }
        if (connectBy != null ? !connectBy.equals(that.connectBy) : that.connectBy != null) {
            return false;
        }
        if (orderBySiblings != null ? !orderBySiblings.equals(that.orderBySiblings) : that.orderBySiblings != null) {
            return false;
        }
        if (groupBy != null ? !groupBy.equals(that.groupBy) : that.groupBy != null) {
            return false;
        }
        if (orderBy != null ? !orderBy.equals(that.orderBy) : that.orderBy != null) {
            return false;
        }
        if (waitTime != null ? !waitTime.equals(that.waitTime) : that.waitTime != null) {
            return false;
        }
        if (limit != null ? !limit.equals(that.limit) : that.limit != null) {
            return false;
        }
        if (forUpdateOf != null ? !forUpdateOf.equals(that.forUpdateOf) : that.forUpdateOf != null) {
            return false;
        }
        if (distributeBy != null ? !distributeBy.equals(that.distributeBy) : that.distributeBy != null) {
            return false;
        }
        if (sortBy != null ? !sortBy.equals(that.sortBy) : that.sortBy != null) {
            return false;
        }
        if (cachedSelectList != null ? !cachedSelectList.equals(that.cachedSelectList) : that.cachedSelectList != null) {
            return false;
        }
        return dbType == that.dbType;
    }

    /** 新建 SQLSelectQueryBlock，交给 cloneTo 复制节点内容后返回。 */
    public SQLSelectQueryBlock clone() {
        SQLSelectQueryBlock x = new SQLSelectQueryBlock(dbType);
        cloneTo(x);
        return x;
    }

    public List<SQLExpr> getForUpdateOf() {
        if (forUpdateOf == null) {
            forUpdateOf = new ArrayList<SQLExpr>(1);
        }
        return forUpdateOf;
    }

    public int getForUpdateOfSize() {
        if (forUpdateOf == null) {
            return 0;
        }

        return forUpdateOf.size();
    }

    public void cloneSelectListTo(SQLSelectQueryBlock x) {
        x.distionOption = distionOption;
        for (SQLSelectItem item : this.selectList) {
            SQLSelectItem item2 = item.clone();
            item2.setParent(x);
            x.selectList.add(item2);
        }
    }

    /** 将当前节点内容复制到目标对象，with、提示元素、FROM 子句中的数据来源等使用各自的 clone 复制。 */
    public void cloneTo(SQLSelectQueryBlock x) {
        x.parenthesized = parenthesized;
        x.distionOption = distionOption;

        if (with != null) {
            x.setWith(with.clone());
        }

        if (x.selectList.size() > 0) {
            x.selectList.clear();
        }

        if (hints != null) {
            for (SQLCommentHint hint : hints) {
                SQLCommentHint hint1 = hint.clone();
                hint1.setParent(x);
                x.getHints().add(hint1);
            }
        }

        for (SQLSelectItem item : this.selectList) {
            x.addSelectItem(item.clone());
        }

        if (from != null) {
            x.setFrom(from.clone());
        }

        if (into != null) {
            x.setInto(into.clone());
        }

        if (where != null) {
            x.setWhere(where.clone());
        }

        if (startWith != null) {
            x.setStartWith(startWith.clone());
        }

        if (connectBy != null) {
            x.setConnectBy(connectBy.clone());
        }

        x.prior = prior;
        x.noCycle = noCycle;

        if (orderBySiblings != null) {
            x.setOrderBySiblings(orderBySiblings.clone());
        }

        if (groupBy != null) {
            x.setGroupBy(groupBy.clone());
        }

        if (qualify != null) {
            x.setQualify(qualify.clone());
        }

        if (orderBy != null) {
            x.setOrderBy(orderBy.clone());
        }

        if (distributeBy != null) {
            if (x.distributeBy == null) {
                x.distributeBy = new ArrayList<SQLSelectOrderByItem>();
            }

            for (int i = 0; i < distributeBy.size(); i++) {
                SQLSelectOrderByItem item = distributeBy.get(i).clone();
                item.setParent(x);
                x.distributeBy.add(item);
            }
        }

        if (sortBy != null) {
            if (x.sortBy == null) {
                x.sortBy = new ArrayList<SQLSelectOrderByItem>();
            }

            for (int i = 0; i < sortBy.size(); i++) {
                SQLSelectOrderByItem item = sortBy.get(i).clone();
                item.setParent(x);
                x.sortBy.add(item);
            }
        }

        if (clusterBy != null) {
            if (x.clusterBy == null) {
                x.clusterBy = new ArrayList<SQLSelectOrderByItem>();
            }

            for (int i = 0; i < clusterBy.size(); i++) {
                SQLSelectOrderByItem item = clusterBy.get(i).clone();
                item.setParent(x);
                x.clusterBy.add(item);
            }
        }

        x.parenthesized = parenthesized;
        x.forUpdate = forUpdate;
        x.noWait = noWait;
        x.skipLocked = skipLocked;
        x.forShare = forShare;
        if (waitTime != null) {
            x.setWaitTime(waitTime.clone());
        }

        if (limit != null) {
            x.setLimit(limit.clone());
        }
    }

    /** 本方法向 getMappJoinTableSources 等本类调用点返回 SQLTableSource。 */
    public SQLTableSource findTableSource(String alias) {
        if (from == null) {
            return null;
        }
        return from.findTableSource(alias);
    }

    public SQLTableSource findTableSourceWithColumn(String column) {
        if (from == null) {
            return null;
        }
        return from.findTableSourceWithColumn(column);
    }

    /** 按 SQLExprTableSource、SQLName 等对象类型分派，相关处理可继续读 findSelectItem。 */
    public SQLTableSource findTableSourceWithColumn(long columnHash) {
        if (from == null) {
            return null;
        }

        SQLTableSource tableSource = from.findTableSourceWithColumn(columnHash);

        if (tableSource == null && from instanceof SQLExprTableSource) {
            SQLSelectItem selectItem = this.findSelectItem(columnHash);
            if (selectItem != null
                    && selectItem.getExpr() instanceof SQLName
                    && ((SQLName) selectItem.getExpr()).nameHashCode64() == columnHash) {
                tableSource = from;
            }
        }

        return tableSource;
    }

    /** 按原子节点引用定位可替换项，可更新 WHERE 筛选条件、startWith、connectBy 等。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        boolean isReplaced = false;
        if (where == expr) {
            setWhere(target);
            isReplaced = true;
        }

        if (startWith == expr) {
            setStartWith(target);
            isReplaced = true;
        }

        if (connectBy == expr) {
            setConnectBy(target);
            isReplaced = true;
        }

        if (with == expr) {
            setWith((SQLWithSubqueryClause) target);
            isReplaced = true;
        }

        if (from == expr) {
            setFrom((SQLTableSource) target);
            isReplaced = true;
        }

        if (into == expr && target instanceof SQLExprTableSource) {
            setInto((SQLExprTableSource) target);
            isReplaced = true;
        }

        if (qualify == expr) {
            setQualify(target);
            isReplaced = true;
        }

        if (waitTime == expr) {
            setWaitTime(target);
            isReplaced = true;
        }

        if (expr instanceof SQLSelectItem && target instanceof SQLSelectItem) {
            isReplaced = isReplaced || replaceList(selectList, (SQLSelectItem) expr, (SQLSelectItem) target);
        }

        if (expr instanceof SQLSelectOrderByItem && target instanceof SQLSelectOrderByItem) {
            isReplaced = isReplaced || replaceList(distributeBy, (SQLSelectOrderByItem) expr, (SQLSelectOrderByItem) target)
                || replaceList(sortBy, (SQLSelectOrderByItem) expr, (SQLSelectOrderByItem) target)
                || replaceList(clusterBy, (SQLSelectOrderByItem) expr, (SQLSelectOrderByItem) target);
        }

        isReplaced = isReplaced || replaceList(forUpdateOf, expr, target);
        return isReplaced;
    }

    /** 本方法向 replace 等本类调用点返回 boolean。 */
    protected <T extends SQLObject> boolean replaceList(List<T> exprList, T expr, T target) {
        boolean isReplaced = false;
        if (exprList == null) {
            return isReplaced;
        }
        for (int i = 0; i < exprList.size(); i++) {
            if (exprList.get(i) == expr) {
                target.setParent(this);
                exprList.set(i, target);
                isReplaced = true;
            }
        }
        return isReplaced;
    }

    /** 本方法向 findTableSourceWithColumn、findSelectItemAndComputeDataType 等本类调用点返回 SQLSelectItem。 */
    public SQLSelectItem findSelectItem(String ident) {
        if (ident == null) {
            return null;
        }

        long hash = FnvHash.hashCode64(ident);
        return findSelectItem(hash);
    }

    public SQLDataType findSelectItemAndComputeDataType(String ident) {
        if (ident == null) {
            return null;
        }

        long hash = FnvHash.hashCode64(ident);
        return findSelectItemAndComputeDataType(hash);
    }

    /** 按 SQLSubqueryTableSource、SQLExprTableSource 等对象类型分派，相关处理可继续读 findSelectItem、hasAllColumnSelectItem。 */
    public SQLDataType findSelectItemAndComputeDataType(long identHash) {
        SQLSelectItem selectItem = findSelectItem(identHash);
        if (selectItem != null) {
            return selectItem.computeDataType();
        }

        if (hasAllColumnSelectItem()) {
            if (from instanceof SQLSubqueryTableSource) {
                SQLSelectQueryBlock firstQueryBlock = ((SQLSubqueryTableSource) from).getSelect().getFirstQueryBlock();
                if (firstQueryBlock != null) {
                    return firstQueryBlock.findSelectItemAndComputeDataType(identHash);
                }
            } else if (from instanceof SQLExprTableSource
                    && ((SQLExprTableSource) from).getExpr() instanceof SQLIdentifierExpr
            ) {
                for (SQLObject parent = this.parent; parent != null; parent = parent.getParent()) {
                    if (parent instanceof SQLSelect) {
                        SQLWithSubqueryClause.Entry queryEntry = ((SQLSelect) parent).findWithSubQueryEntry(((SQLIdentifierExpr) ((SQLExprTableSource) from).getExpr()).getName());
                        if (queryEntry != null) {
                            return queryEntry.getSubQuery().findSelectItemAndComputeDataType(identHash);
                        }
                    }
                }
            }
        }
        return null;
    }

    /** 根据运行时类型分别处理 SQLAllColumnExpr、SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public boolean hasAllColumnSelectItem() {
        for (SQLSelectItem selectItem : selectList) {
            if (selectItem.getExpr() instanceof SQLAllColumnExpr) {
                SQLAllColumnExpr expr = (SQLAllColumnExpr) selectItem.getExpr();
                SQLExpr owner = expr.getOwner();
                if (owner == null) {
                    return true;
                }
                if (owner instanceof SQLIdentifierExpr
                        && from != null
                        && ((SQLIdentifierExpr) owner).getName().equals(from.computeAlias())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLAllColumnExpr、SQLJoinTableSource、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public SQLSelectItem findSelectItem(long identHash) {
        for (SQLSelectItem item : this.selectList) {
            if (item.match(identHash)) {
                return item;
            }
        }

        if (from == null) {
            return null;
        }

        if (selectList.size() == 1
                && selectList.get(0).getExpr() instanceof SQLAllColumnExpr) {
            SQLTableSource matchedTableSource = from.findTableSourceWithColumn(identHash);
            if (matchedTableSource != null) {
                return selectList.get(0);
            }
        }

        SQLSelectItem ownerAllItem = null;
        for (SQLSelectItem item : this.selectList) {
            SQLExpr itemExpr = item.getExpr();
//            if (itemExpr instanceof SQLAllColumnExpr && !(from instanceof SQLJoinTableSource)) {
//                if (ownerAllItem != null) {
//                    return null; // dup *
//                }
//                ownerAllItem = item;
//                continue;
//            }

            if (itemExpr instanceof SQLPropertyExpr
                    && ((SQLPropertyExpr) itemExpr).getName().equals("*")
            ) {
                if (ownerAllItem != null) {
                    return null; // dup *
                }
                ownerAllItem = item;
            }
        }

        if (ownerAllItem != null) {
            return ownerAllItem;
        }

        return null;
    }

    /** 复用同名重载，实际传入 true。 */
    public boolean selectItemHasAllColumn() {
        return selectItemHasAllColumn(true);
    }

    /** 根据运行时类型分别处理 SQLAllColumnExpr、SQLPropertyExpr、SQLSubqueryTableSource，对应分支可在此方法中定位。 */
    public boolean selectItemHasAllColumn(boolean recursive) {
        for (SQLSelectItem item : this.selectList) {
            SQLExpr expr = item.getExpr();

            boolean allColumn = expr instanceof SQLAllColumnExpr
                    || (expr instanceof SQLPropertyExpr && ((SQLPropertyExpr) expr).getName().equals("*"));

            if (allColumn) {
                if (recursive && from instanceof SQLSubqueryTableSource) {
                    SQLSelect subSelect = ((SQLSubqueryTableSource) from).select;
                    SQLSelectQueryBlock queryBlock = subSelect.getQueryBlock();
                    if (queryBlock != null) {
                        return queryBlock.selectItemHasAllColumn();
                    }
                }
                return true;
            }
        }

        return false;
    }

    /** 根据运行时类型分别处理 SQLAllColumnExpr、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public SQLSelectItem findAllColumnSelectItem() {
        SQLSelectItem allColumnItem = null;
        for (SQLSelectItem item : this.selectList) {
            SQLExpr expr = item.getExpr();

            boolean allColumn = expr instanceof SQLAllColumnExpr
                    || (expr instanceof SQLPropertyExpr && ((SQLPropertyExpr) expr).getName().equals("*"));

            if (allColumnItem != null) {
                return null; // duplicateAllColumn
            }
            allColumnItem = item;
        }

        return allColumnItem;
    }

    public SQLColumnDefinition findColumn(String columnName) {
        if (from == null) {
            return null;
        }

        long hash = FnvHash.hashCode64(columnName);
        return from.findColumn(hash);
    }

    /** 按 SQLColumnDefinition、SQLSelectItem 等对象类型分派，相关处理可继续读 resolveColum。 */
    public SQLColumnDefinition findColumn(long columnNameHash) {
        SQLObject object = resolveColum(columnNameHash);
        if (object instanceof SQLColumnDefinition) {
            return (SQLColumnDefinition) object;
        } else if (object instanceof SQLSelectItem) {
            SQLExpr expr = ((SQLSelectItem) object).getExpr();
            if (expr instanceof SQLName) {
                return ((SQLName) expr).getResolvedColumn();
            }
        }
        return null;
    }

    /** 按 SQLAllColumnExpr、SQLPropertyExpr 等对象类型分派，相关处理可继续读 findSelectItem、getParent。 */
    public SQLObject resolveColum(long columnNameHash) {
        final SQLSelectItem selectItem = findSelectItem(columnNameHash);
        if (selectItem != null) {
            SQLExpr selectItemExpr = selectItem.getExpr();
            if (selectItemExpr instanceof SQLAllColumnExpr) {
                SQLObject resolveColumn = from.resolveColum(columnNameHash);
                if (resolveColumn != null) {
                    return resolveColumn;
                }
            } else if (selectItemExpr instanceof SQLPropertyExpr
                    && ((SQLPropertyExpr) selectItemExpr).getName().equals("*")) {
                SQLTableSource resolvedTableSource = ((SQLPropertyExpr) selectItemExpr).getResolvedTableSource();
                if (resolvedTableSource instanceof SQLSubqueryTableSource) {
                    boolean isParentTableSource = false;
                    for (SQLObject parent = this.getParent(); parent != null; parent = parent.getParent()) {
                        if (parent == resolvedTableSource) {
                            isParentTableSource = true;
                            break;
                        }
                    }

                    if (isParentTableSource) {
                        return null;
                    }

                    SQLObject resolveColumn = resolvedTableSource.resolveColum(columnNameHash);
                    if (resolveColumn != null) {
                        return resolveColumn;
                    }
                }
            }

            return selectItem;
        }

        if (from != null) {
            return from.resolveColum(columnNameHash);
        } else {
            return null;
        }
    }

    public void addCondition(String conditionSql) {
        if (conditionSql == null || conditionSql.length() == 0) {
            return;
        }

        SQLExpr condition = SQLUtils.toSQLExpr(conditionSql, dbType);
        addCondition(condition);
    }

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
                SQLExpr item = items.get(i);
                if (item.equals(condition)) {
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

    public void limit(int rowCount, int offset) {
        SQLLimit limit = new SQLLimit();
        limit.setRowCount(new SQLIntegerExpr(rowCount));
        if (offset > 0) {
            limit.setOffset(new SQLIntegerExpr(offset));
        }

        setLimit(limit);
    }

    /** 读取 cachedSelectList 列表，结果来自当前对象的 cachedSelectList 字段。 */
    public String getCachedSelectList() {
        return cachedSelectList;
    }

    public void setCachedSelectList(String cachedSelectList, long cachedSelectListHash) {
        this.cachedSelectList = cachedSelectList;
        this.cachedSelectListHash = cachedSelectListHash;
    }

    /** 返回 cachedSelectListHash 字段，同一属性也由 setCachedSelectList 访问。 */
    public long getCachedSelectListHash() {
        return cachedSelectListHash;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHintsDirect() {
        return hints;
    }

    public List<SQLCommentHint> getHints() {
        if (hints == null) {
            hints = new ArrayList<SQLCommentHint>(2);
        }
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    public int getHintsSize() {
        if (hints == null) {
            return 0;
        }

        return hints.size();
    }

    /** 根据运行时类型分别处理 SQLSelect、SQLUnionQuery，对应分支可在此方法中定位。 */
    public boolean replaceInParent(SQLSelectQuery x) {
        if (parent instanceof SQLSelect) {
            ((SQLSelect) parent).setQuery(x);
            return true;
        }

        if (parent instanceof SQLUnionQuery) {
            SQLUnionQuery union = (SQLUnionQuery) parent;
            return union.replace(this, x);
        }

        return false;
    }

    public List<SQLSelectOrderByItem> getClusterBy() {
        if (clusterBy == null) {
            clusterBy = new ArrayList<SQLSelectOrderByItem>();
        }

        return clusterBy;
    }

    /** 返回对象持有的 clusterBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getClusterByDirect() {
        return clusterBy;
    }

    /** 追加 clusterBy，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void addClusterBy(SQLSelectOrderByItem item) {
        if (clusterBy == null) {
            clusterBy = new ArrayList<SQLSelectOrderByItem>();
        }
        if (item != null) {
            item.setParent(this);
        }
        this.clusterBy.add(item);
    }

    /** 根据运行时类型分别处理 OdpsUDTFSQLSelectItem、SQLAllColumnExpr、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public List<String> computeSelecteListAlias() {
        List<String> aliasList = new ArrayList<String>();

        for (SQLSelectItem item : this.selectList) {
            if (item instanceof OdpsUDTFSQLSelectItem) {
                aliasList.addAll(((OdpsUDTFSQLSelectItem) item).getAliasList());
            } else {
                SQLExpr expr = item.getExpr();
                if (expr instanceof SQLAllColumnExpr) {
                    // TODO
                } else if (expr instanceof SQLPropertyExpr && ((SQLPropertyExpr) expr).getName().equals("*")) {
                    // TODO
                } else {
                    aliasList.add(item.computeAlias());
                }
            }
        }

        return aliasList;
    }

    /** 按 SQLMethodInvokeExpr 等对象类型分派，相关处理可继续读 findTableSource。 */
    public List<SQLTableSource> getMappJoinTableSources() {
        if (hints == null) {
            return Collections.emptyList();
        }

        List<SQLTableSource> tableSources = null;
        for (SQLCommentHint hint : hints) {
            String text = hint.getText();
            if (text.startsWith("+")) {
                SQLExpr hintExpr = SQLUtils.toSQLExpr(text.substring(1), dbType);
                if (hintExpr instanceof SQLMethodInvokeExpr) {
                    SQLMethodInvokeExpr func = (SQLMethodInvokeExpr) hintExpr;
                    if (func.methodNameHashCode64() == FnvHash.Constants.MAPJOIN) {
                        for (SQLExpr arg : func.getArguments()) {
                            SQLIdentifierExpr tablename = (SQLIdentifierExpr) arg;
                            SQLTableSource tableSource = findTableSource(tablename.getName());
                            if (tableSources == null) {
                                tableSources = new ArrayList<SQLTableSource>(2);
                            }
                            tableSources.add(tableSource);
                        }
                    }
                }
            }
        }

        if (tableSources == null) {
            return Collections.emptyList();
        }

        return tableSources;
    }

    /** 根据运行时类型分别处理 SQLMethodInvokeExpr，对应分支可在此方法中定位。 */
    public boolean clearMapJoinHint() {
        if (hints == null) {
            return false;
        }

        int removeCount = 0;
        for (int i = hints.size() - 1; i >= 0; i--) {
            SQLCommentHint hint = hints.get(i);
            String text = hint.getText();
            if (text.startsWith("+")) {
                SQLExpr hintExpr = SQLUtils.toSQLExpr(text.substring(1), dbType);
                if (hintExpr instanceof SQLMethodInvokeExpr) {
                    SQLMethodInvokeExpr func = (SQLMethodInvokeExpr) hintExpr;
                    if (func.methodNameHashCode64() == FnvHash.Constants.MAPJOIN) {
                        hints.remove(i);
                        removeCount++;
                    }
                }
            }
        }
        return removeCount > 0;
    }

    /** 取得 with 对应的 SQLWithSubqueryClause 子结构。 */
    public SQLWithSubqueryClause getWith() {
        return with;
    }

    /** 设置 with，并把传入子节点的父引用指向当前 SQLSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setWith(SQLWithSubqueryClause x) {
        if (x != null) {
            x.setParent(this);
        }
        this.with = x;
    }
}
