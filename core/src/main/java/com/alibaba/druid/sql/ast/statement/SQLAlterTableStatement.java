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
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE 语句节点，保存 only、表来源、子项列表等。 */
public class SQLAlterTableStatement extends SQLStatementImpl implements SQLDDLStatement, SQLAlterStatement {
    private boolean only;
    private SQLExprTableSource tableSource;
    private List<SQLAlterTableItem> items = new ArrayList<SQLAlterTableItem>();

    // for mysql
    private boolean ignore;
    private boolean online;
    private boolean offline;

    private boolean updateGlobalIndexes;
    private boolean invalidateGlobalIndexes;

    private boolean removePatiting;
    private boolean upgradePatiting;
    private List<SQLAssignItem> tableOptions = new ArrayList<>();
    private List<SQLName> unsetTableOptions = new ArrayList<>();
    private SQLPartitionBy partition;

    // odps
    private boolean mergeSmallFiles;
    protected boolean range;
    protected final List<SQLSelectOrderByItem> clusteredBy = new ArrayList<SQLSelectOrderByItem>();
    protected final List<SQLSelectOrderByItem> sortedBy = new ArrayList<SQLSelectOrderByItem>();
    protected int buckets;
    protected int shards;

    private boolean ifExists;
    private boolean notClustered;

    // clickhouse
    private SQLName on;

    public SQLAlterTableStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLAlterTableStatement(DbType dbType) {
        super(dbType);
    }

    /** 读取 SQLAlterTableStatement 上保存的 only 标志。 */
    public boolean isOnly() {
        return only;
    }

    /** 将 only 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnly(boolean only) {
        this.only = only;
    }

    /** 读取 SQLAlterTableStatement 上保存的 ignore 标志。 */
    public boolean isIgnore() {
        return ignore;
    }

    /** 将 ignore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnore(boolean ignore) {
        this.ignore = ignore;
    }

    /** 读取 SQLAlterTableStatement 上保存的 online 标志。 */
    public boolean isOnline() {
        return online;
    }

    /** 将 online 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnline(boolean online) {
        this.online = online;
    }

    /** 读取 SQLAlterTableStatement 上保存的 offline 标志。 */
    public boolean isOffline() {
        return offline;
    }

    /** 将 offline 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOffline(boolean offline) {
        this.offline = offline;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 读取 SQLAlterTableStatement 上保存的 removePatiting 标志。 */
    public boolean isRemovePatiting() {
        return removePatiting;
    }

    /** 将 removePatiting 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRemovePatiting(boolean removePatiting) {
        this.removePatiting = removePatiting;
    }

    /** 读取 SQLAlterTableStatement 上保存的 upgradePatiting 标志。 */
    public boolean isUpgradePatiting() {
        return upgradePatiting;
    }

    /** 将 upgradePatiting 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUpgradePatiting(boolean upgradePatiting) {
        this.upgradePatiting = upgradePatiting;
    }

    /** 读取 SQLAlterTableStatement 上保存的 updateGlobalIndexes 标志。 */
    public boolean isUpdateGlobalIndexes() {
        return updateGlobalIndexes;
    }

    /** 将 updateGlobalIndexes 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUpdateGlobalIndexes(boolean updateGlobalIndexes) {
        this.updateGlobalIndexes = updateGlobalIndexes;
    }

    /** 读取 SQLAlterTableStatement 上保存的 invalidateGlobalIndexes 标志。 */
    public boolean isInvalidateGlobalIndexes() {
        return invalidateGlobalIndexes;
    }

    /** 将 invalidateGlobalIndexes 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setInvalidateGlobalIndexes(boolean invalidateGlobalIndexes) {
        this.invalidateGlobalIndexes = invalidateGlobalIndexes;
    }

    /** 读取 SQLAlterTableStatement 上保存的 mergeSmallFiles 标志。 */
    public boolean isMergeSmallFiles() {
        return mergeSmallFiles;
    }

    /** 将 mergeSmallFiles 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMergeSmallFiles(boolean mergeSmallFiles) {
        this.mergeSmallFiles = mergeSmallFiles;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAlterTableItem> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLAlterTableStatement，使其能回溯所属语法结构。 */
    public void addItem(SQLAlterTableItem item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 把传入的 SQLExprTableSource 直接保存为表来源。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        this.tableSource = tableSource;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(table)。 */
    public void setTableSource(SQLExpr table) {
        this.setTableSource(new SQLExprTableSource(table));
    }

    /** 本方法向 getSchema 等本类调用点返回 SQLName。 */
    public SQLName getName() {
        if (getTableSource() == null) {
            return null;
        }
        return (SQLName) getTableSource().getExpr();
    }

    public long nameHashCode64() {
        if (getTableSource() == null) {
            return 0L;
        }
        return ((SQLName) getTableSource().getExpr()).nameHashCode64();
    }

    /** 由 this.setTableSource 完成当前操作。 */
    public void setName(SQLName name) {
        this.setTableSource(new SQLExprTableSource(name));
    }

    /** 返回对象持有的 tableOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getTableOptions() {
        return tableOptions;
    }

    /** 返回对象持有的 unsetTableOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getUnsetTableOptions() {
        return unsetTableOptions;
    }

    /** 取得分区定义对应的 SQLPartitionBy 子结构。 */
    public SQLPartitionBy getPartition() {
        return partition;
    }

    /** 把传入的 SQLPartitionBy 直接保存为分区定义。 */
    public void setPartition(SQLPartitionBy partition) {
        this.partition = partition;
    }

    /** 将当前 SQLAlterTableStatement 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getTableSource());
            acceptChild(visitor, getItems());
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表来源、子项列表，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (tableSource != null) {
            children.add(tableSource);
        }
        children.addAll(this.items);
        return children;
    }

    /** 根据 SQLIdentifierExpr、SQLPropertyExpr 等节点类型提取名称。 */
    public String getTableName() {
        if (tableSource == null) {
            return null;
        }
        SQLExpr expr = ((SQLExprTableSource) tableSource).getExpr();
        if (expr instanceof SQLIdentifierExpr) {
            return ((SQLIdentifierExpr) expr).getName();
        } else if (expr instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) expr).getName();
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String getSchema() {
        SQLName name = getName();
        if (name == null) {
            return null;
        }

        if (name instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) name).getOwnernName();
        }

        return null;
    }

    /** 更新子项列表，后续读取使用当前字段 items。 */
    public void setItems(List<SQLAlterTableItem> items) {
        this.items = items;
    }

    /** 读取 SQLAlterTableStatement 上保存的 range 标志。 */
    public boolean isRange() {
        return range;
    }

    /** 将 range 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRange(boolean range) {
        this.range = range;
    }

    /** 返回对象持有的 clusteredBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getClusteredBy() {
        return clusteredBy;
    }

    /** 追加 clusteredByItem，并把传入子节点的父引用指向当前 SQLAlterTableStatement，使其能回溯所属语法结构。 */
    public void addClusteredByItem(SQLSelectOrderByItem item) {
        item.setParent(this);
        this.clusteredBy.add(item);
    }

    /** 返回对象持有的 sortedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getSortedBy() {
        return sortedBy;
    }

    /** 追加 sortedByItem，并把传入子节点的父引用指向当前 SQLAlterTableStatement，使其能回溯所属语法结构。 */
    public void addSortedByItem(SQLSelectOrderByItem item) {
        item.setParent(this);
        this.sortedBy.add(item);
    }

    public int getBuckets() {
        return buckets;
    }

    /** 将 buckets 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setBuckets(int buckets) {
        this.buckets = buckets;
    }

    public int getShards() {
        return shards;
    }

    /** 将 shards 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setShards(int shards) {
        this.shards = shards;
    }

    /** 读取 SQLAlterTableStatement 上保存的 notClustered 标志。 */
    public boolean isNotClustered() {
        return notClustered;
    }

    /** 将 notClustered 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNotClustered(boolean notClustered) {
        this.notClustered = notClustered;
    }

    /** 返回 DDLObjectType.TABLE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.TABLE;
    }

    /** 取得 ON 条件对应的 SQLName 子结构。 */
    public SQLName getOn() {
        return on;
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SQLAlterTableStatement，使其能回溯所属语法结构。 */
    public void setOn(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.on = x;
    }
}
