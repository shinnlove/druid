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
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 TRUNCATE 语句节点，保存 tableSources、purgeSnapshotLog、only 等。 */
public class SQLTruncateStatement extends SQLStatementImpl {
    protected List<SQLExprTableSource> tableSources = new ArrayList<SQLExprTableSource>(2);
    private boolean purgeSnapshotLog;
    private boolean only;
    private Boolean restartIdentity;
    private Boolean cascade;

    // db2
    private boolean dropStorage;
    private boolean reuseStorage;
    private boolean immediate;
    private boolean ignoreDeleteTriggers;
    private boolean restrictWhenDeleteTriggers;
    private boolean continueIdentity;
    protected boolean ifExists;
    protected List<SQLAssignItem> partitions = new ArrayList<SQLAssignItem>();

    // adb
    protected boolean partitionAll;
    protected List<SQLIntegerExpr> partitionsForADB = new ArrayList<SQLIntegerExpr>();

    public SQLTruncateStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLTruncateStatement(DbType dbType) {
        super(dbType);
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTableSources() {
        return tableSources;
    }

    /** 将 tableSources 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setTableSources(List<SQLExprTableSource> tableSources) {
        this.tableSources = tableSources;
    }

    /** 追加表来源，并把传入子节点的父引用指向当前 SQLTruncateStatement，使其能回溯所属语法结构。 */
    public void addTableSource(SQLName name) {
        SQLExprTableSource tableSource = new SQLExprTableSource(name);
        tableSource.setParent(this);
        this.tableSources.add(tableSource);
    }

    /** 将当前 SQLTruncateStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tableSources，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSources);
        }
        visitor.endVisit(this);
    }

    /** 读取 SQLTruncateStatement 上保存的 purgeSnapshotLog 标志。 */
    public boolean isPurgeSnapshotLog() {
        return purgeSnapshotLog;
    }

    /** 将 purgeSnapshotLog 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPurgeSnapshotLog(boolean purgeSnapshotLog) {
        this.purgeSnapshotLog = purgeSnapshotLog;
    }

    /** 读取 SQLTruncateStatement 上保存的 only 标志。 */
    public boolean isOnly() {
        return only;
    }

    /** 将 only 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnly(boolean only) {
        this.only = only;
    }

    /** 读取 SQLTruncateStatement 上保存的 restartIdentity 标志。 */
    public Boolean getRestartIdentity() {
        return restartIdentity;
    }

    /** 将 restartIdentity 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestartIdentity(Boolean restartIdentity) {
        this.restartIdentity = restartIdentity;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public Boolean getCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(Boolean cascade) {
        this.cascade = cascade;
    }

    /** 读取 SQLTruncateStatement 上保存的 dropStorage 标志。 */
    public boolean isDropStorage() {
        return dropStorage;
    }

    /** 将 dropStorage 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDropStorage(boolean dropStorage) {
        this.dropStorage = dropStorage;
    }

    /** 读取 SQLTruncateStatement 上保存的 reuseStorage 标志。 */
    public boolean isReuseStorage() {
        return reuseStorage;
    }

    /** 将 reuseStorage 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReuseStorage(boolean reuseStorage) {
        this.reuseStorage = reuseStorage;
    }

    /** 读取 SQLTruncateStatement 上保存的 immediate 标志。 */
    public boolean isImmediate() {
        return immediate;
    }

    /** 将 immediate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setImmediate(boolean immediate) {
        this.immediate = immediate;
    }

    /** 读取 SQLTruncateStatement 上保存的 ignoreDeleteTriggers 标志。 */
    public boolean isIgnoreDeleteTriggers() {
        return ignoreDeleteTriggers;
    }

    /** 将 ignoreDeleteTriggers 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnoreDeleteTriggers(boolean ignoreDeleteTriggers) {
        this.ignoreDeleteTriggers = ignoreDeleteTriggers;
    }

    /** 读取 SQLTruncateStatement 上保存的 restrictWhenDeleteTriggers 标志。 */
    public boolean isRestrictWhenDeleteTriggers() {
        return restrictWhenDeleteTriggers;
    }

    /** 将 restrictWhenDeleteTriggers 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrictWhenDeleteTriggers(boolean restrictWhenDeleteTriggers) {
        this.restrictWhenDeleteTriggers = restrictWhenDeleteTriggers;
    }

    /** 读取 SQLTruncateStatement 上保存的 continueIdentity 标志。 */
    public boolean isContinueIdentity() {
        return continueIdentity;
    }

    /** 将 continueIdentity 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setContinueIdentity(boolean continueIdentity) {
        this.continueIdentity = continueIdentity;
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return tableSources;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 读取 SQLTruncateStatement 上保存的 partitionAll 标志。 */
    public boolean isPartitionAll() {
        return partitionAll;
    }

    /** 将 partitionAll 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPartitionAll(boolean partitionAll) {
        this.partitionAll = partitionAll;
    }

    /** 返回对象持有的 partitionsForADB 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIntegerExpr> getPartitionsForADB() {
        return partitionsForADB;
    }

}
