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

/** 通用 SQL 的 CREATE INDEX 语句节点，保存索引定义、concurrently、tablespace 等。 */
public class SQLCreateIndexStatement extends SQLStatementImpl implements SQLCreateStatement, SQLIndex {
    private SQLIndexDefinition indexDefinition = new SQLIndexDefinition();

    private boolean concurrently; // for pg
    protected SQLName tablespace; // for oracle
    protected boolean deferedRebuild;
    protected SQLTableSource in;
    protected SQLExternalRecordFormat rowFormat;
    protected SQLName storedAs;
    protected List<SQLAssignItem> properties = new ArrayList<SQLAssignItem>();
    protected List<SQLAssignItem> tableProperties = new ArrayList<SQLAssignItem>();
    protected boolean storing;
    protected boolean ifNotExists;

    public SQLCreateIndexStatement() {
        indexDefinition.setParent(this);
    }

    public SQLCreateIndexStatement(DbType dbType) {
        super(dbType);
        indexDefinition.setParent(this);
    }

    /** 取得索引定义对应的 SQLIndexDefinition 子结构。 */
    public SQLIndexDefinition getIndexDefinition() {
        return indexDefinition;
    }

    /** 由 indexDefinition.getTable 完成返回值计算。 */
    public SQLTableSource getTable() {
        return indexDefinition.getTable();
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(table)。 */
    public void setTable(SQLName table) {
        this.setTable(new SQLExprTableSource(table));
    }

    /** 由 indexDefinition.setTable 完成当前操作。 */
    public void setTable(SQLTableSource table) {
        indexDefinition.setTable(table);
    }

    /** 根据 SQLExprTableSource、SQLIdentifierExpr 等节点类型提取名称。 */
    public String getTableName() {
        if (indexDefinition.getTable() instanceof SQLExprTableSource) {
            SQLExpr expr = ((SQLExprTableSource) indexDefinition.getTable()).getExpr();
            if (expr instanceof SQLIdentifierExpr) {
                return ((SQLIdentifierExpr) expr).getName();
            } else if (expr instanceof SQLPropertyExpr) {
                return ((SQLPropertyExpr) expr).getName();
            }
        }

        return null;
    }

    /** 由 indexDefinition.getColumns 完成返回值计算。 */
    public List<SQLSelectOrderByItem> getItems() {
        return indexDefinition.getColumns();
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLCreateIndexStatement，使其能回溯所属语法结构。 */
    public void addItem(SQLSelectOrderByItem item) {
        if (item != null) {
            item.setParent(this);
        }
        indexDefinition.getColumns().add(item);
    }

    /** 由 indexDefinition.getName 完成返回值计算。 */
    public SQLName getName() {
        return indexDefinition.getName();
    }

    /** 由 indexDefinition.setName 完成当前操作。 */
    public void setName(SQLName name) {
        indexDefinition.setName(name);
    }

    /** 由 indexDefinition.getType 完成返回值计算。 */
    public String getType() {
        return indexDefinition.getType();
    }

    /** 由 indexDefinition.setType 完成当前操作。 */
    public void setType(String type) {
        indexDefinition.setType(type);
    }

    public String getUsing() {
        return indexDefinition.hasOptions() ? indexDefinition.getOptions().getIndexType() : null;
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setUsing(String using) {
        indexDefinition.getOptions().setIndexType(using);
    }

    /** 将当前 SQLCreateIndexStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tablespace、in，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, indexDefinition.getName());
            acceptChild(visitor, indexDefinition.getTable());
            acceptChild(visitor, indexDefinition.getColumns());
            acceptChild(visitor, tablespace);
            acceptChild(visitor, in);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露索引定义，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (indexDefinition.getName() != null) {
            children.add(indexDefinition.getName());
        }

        if (indexDefinition.getTable() != null) {
            children.add(indexDefinition.getTable());
        }

        children.addAll(indexDefinition.getColumns());
        return children;
    }

    /** 根据运行时类型分别处理 SQLExprTableSource、SQLName、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String getSchema() {
        SQLName name = null;
        if (indexDefinition.getTable() instanceof SQLExprTableSource) {
            SQLExpr expr = ((SQLExprTableSource) indexDefinition.getTable()).getExpr();
            if (expr instanceof SQLName) {
                name = (SQLName) expr;
            }
        }

        if (name == null) {
            return null;
        }

        if (name instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) name).getOwnernName();
        }

        return null;
    }

    /** 新建 SQLCreateIndexStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLCreateIndexStatement clone() {
        SQLCreateIndexStatement x = new SQLCreateIndexStatement();
        indexDefinition.cloneTo(x.indexDefinition);
        x.setIfNotExists(ifNotExists);
        return x;
    }

    public SQLExpr getComment() {
        return indexDefinition.hasOptions() ? indexDefinition.getOptions().getComment() : null;
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setComment(SQLExpr x) {
        indexDefinition.getOptions().setComment(x);
    }

    /** 取得 tablespace 对应的 SQLName 子结构。 */
    public SQLName getTablespace() {
        return tablespace;
    }

    /** 设置 tablespace，并把传入子节点的父引用指向当前 SQLCreateIndexStatement，使其能回溯所属语法结构。 */
    public void setTablespace(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.tablespace = x;
    }

    /** 读取 SQLCreateIndexStatement 上保存的 concurrently 标志。 */
    public boolean isConcurrently() {
        return concurrently;
    }

    /** 将 concurrently 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setConcurrently(boolean concurrently) {
        this.concurrently = concurrently;
    }

    /** 由 indexDefinition.getCompatibleOptions 完成返回值计算。 */
    public List<SQLAssignItem> getOptions() {
        return indexDefinition.getCompatibleOptions();
    }

    /** 读取 SQLCreateIndexStatement 上保存的 deferedRebuild 标志。 */
    public boolean isDeferedRebuild() {
        return deferedRebuild;
    }

    /** 将 deferedRebuild 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeferedRebuild(boolean deferedRebuild) {
        this.deferedRebuild = deferedRebuild;
    }

    /** 取得 in 对应的 SQLTableSource 子结构。 */
    public SQLTableSource getIn() {
        return in;
    }

    public void setIn(SQLName x) {
        if (x == null) {
            this.in = null;
            return;
        }
        setIn(new SQLExprTableSource(x));
    }

    /** 设置 in，并把传入子节点的父引用指向当前 SQLCreateIndexStatement，使其能回溯所属语法结构。 */
    public void setIn(SQLTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.in = x;
    }

    /** 取得 storedAs 对应的 SQLName 子结构。 */
    public SQLName getStoredAs() {
        return storedAs;
    }

    /** 设置 storedAs，并把传入子节点的父引用指向当前 SQLCreateIndexStatement，使其能回溯所属语法结构。 */
    public void setStoredAs(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedAs = x;
    }

    /** 取得 rowFormat 对应的 SQLExternalRecordFormat 子结构。 */
    public SQLExternalRecordFormat getRowFormat() {
        return rowFormat;
    }

    /** 设置 rowFormat，并把传入子节点的父引用指向当前 SQLCreateIndexStatement，使其能回溯所属语法结构。 */
    public void setRowFormat(SQLExternalRecordFormat x) {
        if (x != null) {
            x.setParent(this);
        }
        this.rowFormat = x;
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }

    /** 返回对象持有的 tableProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getTableProperties() {
        return tableProperties;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SQLCreateIndexStatement，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        assignItem.setParent(this);
        // Add both with same object.
        indexDefinition.getOptions().getOtherOptions().add(assignItem);
        indexDefinition.getCompatibleOptions().add(assignItem);
    }

    /** 由 indexDefinition.isGlobal 完成返回值计算。 */
    public boolean isGlobal() {
        return indexDefinition.isGlobal();
    }

    /** 由 indexDefinition.setGlobal 完成当前操作。 */
    public void setGlobal(boolean global) {
        indexDefinition.setGlobal(global);
    }

    /** 由 indexDefinition.isLocal 完成返回值计算。 */
    public boolean isLocal() {
        return indexDefinition.isLocal();
    }

    /** 由 indexDefinition.setLocal 完成当前操作。 */
    public void setLocal(boolean local) {
        indexDefinition.setLocal(local);
    }

    /** 由 indexDefinition.getDbPartitionBy 完成返回值计算。 */
    public SQLExpr getDbPartitionBy() {
        return indexDefinition.getDbPartitionBy();
    }

    /** 由 indexDefinition.setDbPartitionBy 完成当前操作。 */
    public void setDbPartitionBy(SQLExpr x) {
        indexDefinition.setDbPartitionBy(x);
    }

    /** 由 indexDefinition.getTbPartitions 完成返回值计算。 */
    public SQLExpr getTablePartitions() {
        return indexDefinition.getTbPartitions();
    }

    /** 由 indexDefinition.setTbPartitions 完成当前操作。 */
    public void setTablePartitions(SQLExpr x) {
        indexDefinition.setTbPartitions(x);
    }

    /** 由 indexDefinition.getTbPartitionBy 完成返回值计算。 */
    public SQLExpr getTablePartitionBy() {
        return indexDefinition.getTbPartitionBy();
    }

    /** 由 indexDefinition.setTbPartitionBy 完成当前操作。 */
    public void setTablePartitionBy(SQLExpr x) {
        indexDefinition.setTbPartitionBy(x);
    }

    /** 读取 SQLCreateIndexStatement 上保存的 storing 标志。 */
    public boolean isStoring() {
        return storing;
    }

    /** 将 storing 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setStoring(boolean storing) {
        this.storing = storing;
    }

    /** 由 indexDefinition.getCovering 完成返回值计算。 */
    @Override
    public List<SQLName> getCovering() {
        return indexDefinition.getCovering();
    }

    /** 由 indexDefinition.getColumns 完成返回值计算。 */
    @Override
    public List<SQLSelectOrderByItem> getColumns() {
        return indexDefinition.getColumns();
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 返回 DDLObjectType.INDEX 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.INDEX;
    }
}
