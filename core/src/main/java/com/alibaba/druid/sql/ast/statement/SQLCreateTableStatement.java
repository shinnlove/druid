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
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlKey;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlPrimaryKey;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlUnique;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlTableIndex;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleCreateSynonymStatement;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.parser.SQLParserUtils;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;
import com.alibaba.druid.util.ListDG;
import com.alibaba.druid.util.lang.Consumer;

import java.math.BigDecimal;
import java.util.*;

/** 通用 SQL 的 CREATE TABLE 语句节点，保存特性位、表来源、列与约束的定义列表等。 */
public class SQLCreateTableStatement extends SQLStatementImpl implements SQLDDLStatement, SQLCreateStatement {
    protected int features;
    protected SQLExprTableSource tableSource;
    protected List<SQLTableElement> tableElementList = new ArrayList<SQLTableElement>();

    // for postgresql
    protected SQLExprTableSource inherits;
    protected SQLSelect select;
    protected SQLExpr comment;
    protected SQLExprTableSource like;

    protected Boolean compress;
    protected Boolean logging;

    protected SQLName tablespace;
    protected SQLPartitionBy partitionBy;
    protected SQLPartitionOf partitionOf;
    protected SQLPartitionBy localPartitioning;
    protected SQLUnique unique;
    protected SQLExpr storedAs;
    protected SQLExpr storedBy;
    protected SQLExpr location;
    protected SQLExpr engine;
    protected SQLOrderBy orderBy;

    protected boolean onCommitPreserveRows;
    protected boolean onCommitDeleteRows;

    // for odps & hive
    protected SQLExternalRecordFormat rowFormat;
    protected final List<SQLColumnDefinition> partitionColumns = new ArrayList<SQLColumnDefinition>(2);
    protected ClusteringType clusteringType;
    protected final List<SQLSelectOrderByItem> clusteredBy = new ArrayList<SQLSelectOrderByItem>();
    protected final List<SQLSelectOrderByItem> sortedBy = new ArrayList<SQLSelectOrderByItem>();
    protected boolean isAutoBucket;
    protected int buckets;
    protected int shards;
    protected final List<SQLAssignItem> tableOptions = new ArrayList<SQLAssignItem>();
//    protected final List<SQLAssignItem> tblProperties = new ArrayList<SQLAssignItem>();

    protected boolean replace;
    protected boolean ignore;
    protected boolean single; // polardbx

    protected SQLExpr lifeCycle;

    public SQLCreateTableStatement() {
        isAutoBucket = false;
    }

    public SQLCreateTableStatement(DbType dbType) {
        super(dbType);
        isAutoBucket = false;
    }

    /** 将当前 SQLCreateTableStatement 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }

    /** 依次把表来源、列与约束的定义列表、inherits、查询节点等交给访问器，在当前节点内保持子项的遍历顺序。 */
    protected void acceptChild(SQLASTVisitor v) {
        this.acceptChild(v, tableSource);
        this.acceptChild(v, tableElementList);
        this.acceptChild(v, inherits);
        this.acceptChild(v, select);
        this.acceptChild(v, comment);
        this.acceptChild(v, like);

        this.acceptChild(v, tablespace);
        this.acceptChild(v, partitionBy);
        this.acceptChild(v, localPartitioning);
        this.acceptChild(v, storedAs);
        this.acceptChild(v, storedBy);
        this.acceptChild(v, location);
        this.acceptChild(v, unique);

        this.acceptChild(v, partitionColumns);
        this.acceptChild(v, clusteredBy);
        this.acceptChild(v, sortedBy);
        this.acceptChild(v, tableOptions);
//        this.acceptChild(v, tblProperties);
        this.acceptChild(v, lifeCycle);
    }

    /** 读取 SQLCreateTableStatement 上保存的 isAutoBucket 标志。 */
    public boolean isAutoBucket() {
        return isAutoBucket;
    }

    /** 将 isAutoBucket 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAutoBucket(boolean autoBucket) {
        isAutoBucket = autoBucket;
    }
    /** 取得存储引擎对应的 SQLExpr 子结构。 */
    public SQLExpr getEngine() {
        return engine;
    }

    /** 设置存储引擎，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setEngine(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.engine = x;
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy orderBy) {
        if (orderBy != null) {
            orderBy.setParent(this);
        }
        this.orderBy = orderBy;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 本方法向 getTableName、getSchema 等本类调用点返回 SQLName。 */
    public SQLName getName() {
        if (tableSource == null) {
            return null;
        }

        return (SQLName) tableSource.getExpr();
    }

    public String getTableName() {
        SQLName name = getName();
        if (name == null) {
            return null;
        }
        return name.getSimpleName();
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

    public void setSchema(String name) {
        if (this.tableSource == null) {
            return;
        }
        tableSource.setSchema(name);
    }

    /** 由 this.setTableSource 完成当前操作。 */
    public void setName(SQLName name) {
        this.setTableSource(new SQLExprTableSource(name));
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(name)。 */
    public void setName(String name) {
        this.setName(new SQLIdentifierExpr(name));
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    public void setTableName(String tableName) {
        SQLExpr name = SQLUtils.toSQLExpr(tableName, dbType);
        setTableSource(new SQLExprTableSource(name));
    }

    /** 复用同名重载，实际传入 feature, true。 */
    public void config(Feature feature) {
        config(feature, true);
    }

    /** 由 feature.isEnabled 完成返回值计算。 */
    public boolean isEnabled(Feature feature) {
        return feature.isEnabled(this.features);
    }

    public void config(Feature feature, boolean state) {
        this.features = feature.config(this.features, state);
    }

    /** 由 Feature.Temporary.isEnabled 完成返回值计算。 */
    public boolean isTemporary() {
        return Feature.Temporary.isEnabled(features);
    }

    /** 将传入配置转换为 Feature.Temporary.config(features, value) 后写入 features。 */
    public void setTemporary(boolean value) {
        this.features = Feature.Temporary.config(features, value);
    }

    /** 返回对象持有的 tableElementList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLTableElement> getTableElementList() {
        return tableElementList;
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition，对应分支可在此方法中定位。 */
    public SQLColumnDefinition getColumn(String columnName) {
        long hashCode64 = FnvHash.hashCode64(columnName);

        for (SQLTableElement e : tableElementList) {
            if (e instanceof SQLColumnDefinition) {
                SQLColumnDefinition column = (SQLColumnDefinition) e;
                if (column.nameHashCode64() == hashCode64) {
                    return column;
                }
            }
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition，对应分支可在此方法中定位。 */
    public List<SQLColumnDefinition> getColumnDefinitions() {
        ArrayList<SQLColumnDefinition> column = new ArrayList<SQLColumnDefinition>();
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLColumnDefinition) {
                column.add((SQLColumnDefinition) element);
            }
        }
        return column;
    }

    public List<String> getColumnNames(boolean normalized) {
        List<String> columnNames = new ArrayList<String>();
        for (SQLColumnDefinition definition : getColumnDefinitions()) {
            String columnName = (definition.getColumnName());
            if (normalized) {
                columnName = SQLUtils.normalize(columnName);
            }
            columnNames.add(columnName);
        }

        return columnNames;
    }

    public List<String> getColumnComments() {
        List<String> comments = new ArrayList<String>();
        for (SQLColumnDefinition definition : getColumnDefinitions()) {
            comments.add(((SQLCharExpr) definition.getComment()).getText());
        }
        return comments;
    }

    /** 根据运行时类型分别处理 MySqlPrimaryKey，对应分支可在此方法中定位。 */
    public List<String> getPrimaryKeyNames() {
        List<String> keys = new ArrayList<String>();
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof MySqlPrimaryKey) {
                List<SQLSelectOrderByItem> columns = ((MySqlPrimaryKey) element).getColumns();
                for (SQLSelectOrderByItem column : columns) {
                    keys.add(SQLUtils.normalize(column.getExpr().toString()));
                }
            }
        }
        return keys;
    }

    public void addColumn(String columnName, String dataType) {
        SQLColumnDefinition column = new SQLColumnDefinition();
        column.setName(columnName);
        column.setDataType(
                SQLParserUtils.createExprParser(dataType, dbType).parseDataType()
        );
        addColumn(column);
    }

    /** 复用同名重载，实际传入 new SQLColumnDefinition(name, dataType)。 */
    public void addColumn(String name, SQLDataType dataType) {
        addColumn(new SQLColumnDefinition(name, dataType));
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void addColumn(SQLColumnDefinition column) {
        if (column == null) {
            throw new IllegalArgumentException();
        }
        column.setParent(this);
        tableElementList.add(column);
    }

    /** 由 Feature.IfNotExists.isEnabled 完成返回值计算。 */
    public boolean isIfNotExists() {
        return Feature.IfNotExists.isEnabled(features);
    }

    /** 将传入配置转换为 Feature.IfNotExists.config(this.features, value) 后写入 features。 */
    public void setIfNotExists(boolean value) {
        this.features = Feature.IfNotExists.config(this.features, value);
    }

    /** 取得 inherits 对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getInherits() {
        return inherits;
    }

    /** 设置 inherits，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setInherits(SQLExprTableSource inherits) {
        if (inherits != null) {
            inherits.setParent(this);
        }
        this.inherits = inherits;
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return select;
    }

    /** 设置查询节点，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setSelect(SQLSelect select) {
        if (select != null) {
            select.setParent(this);
        }
        this.select = select;
    }

    /** 取得唯一性约束对应的 SQLUnique 子结构。 */
    public SQLUnique getUnique() {
        return unique;
    }

    /** 设置唯一性约束，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setUnique(SQLUnique unique) {
        if (unique != null) {
            unique.setParent(this);
        }
        this.unique = unique;
    }

    /** 取得 LIKE 匹配条件对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getLike() {
        return like;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(like)。 */
    public void setLike(SQLName like) {
        this.setLike(new SQLExprTableSource(like));
    }

    /** 设置 LIKE 匹配条件，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setLike(SQLExprTableSource like) {
        if (like != null) {
            like.setParent(this);
        }
        this.like = like;
    }

    /** 读取 SQLCreateTableStatement 上保存的 compress 标志。 */
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 SQLCreateTableStatement 上保存的 logging 标志。 */
    public Boolean getLogging() {
        return logging;
    }

    /** 将 logging 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogging(Boolean logging) {
        this.logging = logging;
    }

    /** 取得 tablespace 对应的 SQLName 子结构。 */
    public SQLName getTablespace() {
        return tablespace;
    }

    /** 设置 tablespace，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setTablespace(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.tablespace = x;
    }

    /** 取得分区子句对应的 SQLPartitionBy 子结构。 */
    public SQLPartitionBy getPartitioning() {
        return partitionBy;
    }

    /** 取得 localPartitioning 对应的 SQLPartitionBy 子结构。 */
    public SQLPartitionBy getLocalPartitioning() {
        return this.localPartitioning;
    }

    /** 设置分区子句，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setPartitionBy(SQLPartitionBy partitionBy) {
        if (partitionBy != null) {
            partitionBy.setParent(this);
        }

        this.partitionBy = partitionBy;
    }

    /** 取得 partitionOf 对应的 SQLPartitionOf 子结构。 */
    public SQLPartitionOf getPartitionOf() {
        return partitionOf;
    }

    /** 设置 partitionOf，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setPartitionOf(SQLPartitionOf partitionOf) {
        if (partitionOf != null) {
            partitionOf.setParent(this);
        }
        this.partitionOf = partitionOf;
    }
    /** 设置 localPartitioning，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setLocalPartitioning(SQLPartitionBy localPartitioning) {
        if (localPartitioning != null) {
            localPartitioning.setParent(this);
        }

        this.localPartitioning = localPartitioning;
    }

    /** 以子节点列表形式暴露表来源、列与约束的定义列表、inherits、查询节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        children.add(tableSource);
        children.addAll(tableElementList);
        if (inherits != null) {
            children.add(inherits);
        }
        if (select != null) {
            children.add(select);
        }
        return children;
    }

    @SuppressWarnings("unchecked")
    public void addBodyBeforeComment(List<String> comments) {
        if (attributes == null) {
            attributes = new HashMap<String, Object>(1);
        }

        List<String> attrComments = (List<String>) attributes.get("rowFormat.body_before_comment");
        if (attrComments == null) {
            attributes.put("rowFormat.body_before_comment", comments);
        } else {
            attrComments.addAll(comments);
        }
    }

    /** 本方法向 hasBodyBeforeComment 等本类调用点返回 List&lt;String&gt;。 */
    @SuppressWarnings("unchecked")
    public List<String> getBodyBeforeCommentsDirect() {
        if (attributes == null) {
            return null;
        }

        return (List<String>) attributes.get("rowFormat.body_before_comment");
    }

    public boolean hasBodyBeforeComment() {
        List<String> comments = getBodyBeforeCommentsDirect();
        if (comments == null) {
            return false;
        }

        return !comments.isEmpty();
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public String computeName() {
        if (tableSource == null) {
            return null;
        }

        SQLExpr expr = tableSource.getExpr();
        if (expr instanceof SQLName) {
            String name = ((SQLName) expr).getSimpleName();
            return SQLUtils.normalize(name);
        }

        return null;
    }

    public boolean containsColumn(String columName) {
        return findColumn(columName) != null;
    }

    /** 本方法向 containsColumn、apply 等本类调用点返回 SQLColumnDefinition。 */
    public SQLColumnDefinition findColumn(String columName) {
        if (columName == null) {
            return null;
        }

        long hash = FnvHash.hashCode64(columName);
        return findColumn(hash);
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition，对应分支可在此方法中定位。 */
    public SQLColumnDefinition findColumn(long columName_hash) {
        for (SQLTableElement element : tableElementList) {
            if (element instanceof SQLColumnDefinition) {
                SQLColumnDefinition column = (SQLColumnDefinition) element;
                if (column.nameHashCode64() == columName_hash) {
                    return column;
                }
            }
        }

        for (SQLColumnDefinition column : partitionColumns) {
            if (column.nameHashCode64() == columName_hash) {
                return column;
            }
        }

        return null;
    }

    /** 按 SQLColumnPrimaryKey 等对象类型分派，相关处理可继续读 findPrimaryKey、getColumnDefinitions。 */
    public boolean isPrimaryColumn(String columnName) {
        SQLPrimaryKey pk = this.findPrimaryKey();

        if (pk != null && pk.containsColumn(columnName)) {
            return true;
        }

        for (SQLColumnDefinition element : this.getColumnDefinitions()) {
            for (SQLColumnConstraint constraint : element.constraints) {
                if (constraint instanceof SQLColumnPrimaryKey
                        && SQLUtils.normalize(element.getColumnName()).equalsIgnoreCase(SQLUtils.normalize(columnName))) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isPrimaryColumn(long columnNameHash) {
        SQLPrimaryKey pk = this.findPrimaryKey();
        if (pk == null) {
            return false;
        }

        return pk.containsColumn(columnNameHash);
    }

    public boolean isOnlyPrimaryKey(long columnNameHash) {
        SQLPrimaryKey pk = this.findPrimaryKey();
        if (pk == null) {
            return false;
        }

        return pk.containsColumn(columnNameHash) && pk.getColumns().size() == 1;
    }

    /**
     * 根据运行时类型分别处理 MySqlUnique、SQLIdentifierExpr、SQLMethodInvokeExpr 等，对应分支可在此方法中定位。
     *
     * only for show columns
     */
    public boolean isMUL(String columnName) {
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof MySqlUnique) {
                MySqlUnique unique = (MySqlUnique) element;

                SQLExpr column = unique.getColumns().get(0).getExpr();
                if (column instanceof SQLIdentifierExpr
                        && SQLUtils.nameEquals(columnName, ((SQLIdentifierExpr) column).getName())) {
                    return unique.getColumns().size() > 1;
                } else if (column instanceof SQLMethodInvokeExpr
                        && SQLUtils.nameEquals(((SQLMethodInvokeExpr) column).getMethodName(), columnName)) {
                    return true;
                }
            } else if (element instanceof MySqlKey) {
                MySqlKey unique = (MySqlKey) element;

                SQLExpr column = unique.getColumns().get(0).getExpr();
                if (column instanceof SQLIdentifierExpr
                        && SQLUtils.nameEquals(columnName, ((SQLIdentifierExpr) column).getName())) {
                    return true;
                } else if (column instanceof SQLMethodInvokeExpr
                        && SQLUtils.nameEquals(((SQLMethodInvokeExpr) column).getMethodName(), columnName)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 根据运行时类型分别处理 MySqlUnique、SQLIdentifierExpr、SQLMethodInvokeExpr，对应分支可在此方法中定位。
     *
     * only for show columns
     */
    public boolean isUNI(String columnName) {
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof MySqlUnique) {
                MySqlUnique unique = (MySqlUnique) element;

                if (unique.getColumns().isEmpty()) {
                    continue;
                }

                SQLExpr column = unique.getColumns().get(0).getExpr();
                if (column instanceof SQLIdentifierExpr
                        && SQLUtils.nameEquals(columnName, ((SQLIdentifierExpr) column).getName())) {
                    return unique.getColumns().size() == 1;
                } else if (column instanceof SQLMethodInvokeExpr
                        && SQLUtils.nameEquals(((SQLMethodInvokeExpr) column).getMethodName(), columnName)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 MySqlUnique，对应分支可在此方法中定位。 */
    public MySqlUnique findUnique(String columnName) {
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof MySqlUnique) {
                MySqlUnique unique = (MySqlUnique) element;

                if (unique.containsColumn(columnName)) {
                    return unique;
                }
            }
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLUniqueConstraint、SQLIdentifierExpr、MySqlTableIndex，对应分支可在此方法中定位。 */
    public SQLTableElement findIndex(String columnName) {
        for (SQLTableElement element : tableElementList) {
            if (element instanceof SQLUniqueConstraint) {
                SQLUniqueConstraint unique = (SQLUniqueConstraint) element;
                for (SQLSelectOrderByItem item : unique.getColumns()) {
                    SQLExpr columnExpr = item.getExpr();
                    if (columnExpr instanceof SQLIdentifierExpr) {
                        String keyColumName = ((SQLIdentifierExpr) columnExpr).getName();
                        keyColumName = SQLUtils.normalize(keyColumName);
                        if (keyColumName.equalsIgnoreCase(columnName)) {
                            return element;
                        }
                    }
                }

            } else if (element instanceof MySqlTableIndex) {
                List<SQLSelectOrderByItem> indexColumns = ((MySqlTableIndex) element).getColumns();
                for (SQLSelectOrderByItem orderByItem : indexColumns) {
                    SQLExpr columnExpr = orderByItem.getExpr();
                    if (columnExpr instanceof SQLIdentifierExpr) {
                        String keyColumName = ((SQLIdentifierExpr) columnExpr).getName();
                        keyColumName = SQLUtils.normalize(keyColumName);
                        if (keyColumName.equalsIgnoreCase(columnName)) {
                            return element;
                        }
                    }
                }
            }

        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition，对应分支可在此方法中定位。 */
    public void forEachColumn(Consumer<SQLColumnDefinition> columnConsumer) {
        if (columnConsumer == null) {
            return;
        }

        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLColumnDefinition) {
                columnConsumer.accept((SQLColumnDefinition) element);
            }
        }
    }

    /** 根据运行时类型分别处理 SQLPrimaryKey，对应分支可在此方法中定位。 */
    public SQLPrimaryKey findPrimaryKey() {
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLPrimaryKey) {
                return (SQLPrimaryKey) element;
            }
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLForeignKeyConstraint，对应分支可在此方法中定位。 */
    public List<SQLForeignKeyConstraint> findForeignKey() {
        List<SQLForeignKeyConstraint> fkList = new ArrayList<SQLForeignKeyConstraint>();
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLForeignKeyConstraint) {
                fkList.add((SQLForeignKeyConstraint) element);
            }
        }
        return fkList;
    }

    /** 根据运行时类型分别处理 SQLForeignKeyConstraint，对应分支可在此方法中定位。 */
    public boolean hashForeignKey() {
        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLForeignKeyConstraint) {
                return true;
            }
        }
        return false;
    }

    public boolean isReferenced(SQLName tableName) {
        if (tableName == null) {
            return false;
        }

        return isReferenced(tableName.getSimpleName());
    }

    /** 根据运行时类型分别处理 SQLForeignKeyConstraint，对应分支可在此方法中定位。 */
    public boolean isReferenced(String tableName) {
        if (tableName == null) {
            return false;
        }

        tableName = SQLUtils.normalize(tableName);

        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLForeignKeyConstraint) {
                SQLForeignKeyConstraint fk = (SQLForeignKeyConstraint) element;
                String refTableName = fk.getReferencedTableName().getSimpleName();

                if (SQLUtils.nameEquals(tableName, refTableName)) {
                    return true;
                }
            }
        }

        return false;
    }

    /** 根据运行时类型分别处理 SQLForeignKeyConstraint，对应分支可在此方法中定位。 */
    public SQLAlterTableStatement foreignKeyToAlterTable() {
        SQLAlterTableStatement stmt = new SQLAlterTableStatement();
        for (int i = this.tableElementList.size() - 1; i >= 0; --i) {
            SQLTableElement element = this.tableElementList.get(i);
            if (element instanceof SQLForeignKeyConstraint) {
                SQLForeignKeyConstraint fk = (SQLForeignKeyConstraint) element;
                this.tableElementList.remove(i);
                stmt.addItem(new SQLAlterTableAddConstraint(fk));
            }
        }

        if (stmt.getItems().isEmpty()) {
            return null;
        }

        stmt.setDbType(getDbType());
        stmt.setTableSource(this.tableSource.clone());

        Collections.reverse(stmt.getItems());

        return stmt;
    }

    /** 根据运行时类型分别处理 SQLCreateTableStatement、SQLForeignKeyConstraint、OracleCreateSynonymStatement，对应分支可在此方法中定位。 */
    public static void sort(List<SQLStatement> stmtList) {
        Map<String, SQLCreateTableStatement> tables = new HashMap<String, SQLCreateTableStatement>();
        Map<String, List<SQLCreateTableStatement>> referencedTables = new HashMap<String, List<SQLCreateTableStatement>>();

        for (SQLStatement stmt : stmtList) {
            if (stmt instanceof SQLCreateTableStatement) {
                SQLCreateTableStatement createTableStmt = (SQLCreateTableStatement) stmt;
                String tableName = createTableStmt.getName().getSimpleName();
                tableName = SQLUtils.normalize(tableName).toLowerCase();
                tables.put(tableName, createTableStmt);
            }
        }

        List<ListDG.Edge> edges = new ArrayList<ListDG.Edge>();

        for (SQLCreateTableStatement stmt : tables.values()) {
            for (SQLTableElement element : stmt.getTableElementList()) {
                if (element instanceof SQLForeignKeyConstraint) {
                    SQLForeignKeyConstraint fk = (SQLForeignKeyConstraint) element;
                    String refTableName = fk.getReferencedTableName().getSimpleName();
                    refTableName = SQLUtils.normalize(refTableName).toLowerCase();

                    SQLCreateTableStatement refTable = tables.get(refTableName);
                    if (refTable != null) {
                        edges.add(new ListDG.Edge(stmt, refTable));
                    }

                    List<SQLCreateTableStatement> referencedList = referencedTables.get(refTableName);
                    if (referencedList == null) {
                        referencedList = new ArrayList<SQLCreateTableStatement>();
                        referencedTables.put(refTableName, referencedList);
                    }
                    referencedList.add(stmt);
                }
            }
        }

        for (SQLStatement stmt : stmtList) {
            if (stmt instanceof OracleCreateSynonymStatement) {
                OracleCreateSynonymStatement createSynonym = (OracleCreateSynonymStatement) stmt;
                SQLName object = createSynonym.getObject();
                String refTableName = object.getSimpleName();
                SQLCreateTableStatement refTable = tables.get(refTableName);
                if (refTable != null) {
                    edges.add(new ListDG.Edge(stmt, refTable));
                }
            }
        }

        ListDG dg = new ListDG(stmtList, edges);

        SQLStatement[] tops = new SQLStatement[stmtList.size()];
        if (dg.topologicalSort(tops)) {
            for (int i = 0, size = stmtList.size(); i < size; ++i) {
                stmtList.set(i, tops[size - i - 1]);
            }
            return;
        }

        List<SQLAlterTableStatement> alterList = new ArrayList<SQLAlterTableStatement>();

        for (int i = edges.size() - 1; i >= 0; --i) {
            ListDG.Edge edge = edges.get(i);
            SQLCreateTableStatement from = (SQLCreateTableStatement) edge.from;
            String fromTableName = from.getName().getSimpleName();
            fromTableName = SQLUtils.normalize(fromTableName).toLowerCase();
            if (referencedTables.containsKey(fromTableName)) {
                edges.remove(i);

                Arrays.fill(tops, null);
                tops = new SQLStatement[stmtList.size()];

                dg = new ListDG(stmtList, edges);
                if (dg.topologicalSort(tops)) {
                    for (int j = 0, size = stmtList.size(); j < size; ++j) {
                        SQLStatement stmt = tops[size - j - 1];
                        stmtList.set(j, stmt);
                    }

                    SQLAlterTableStatement alter = from.foreignKeyToAlterTable();
                    alterList.add(alter);

                    stmtList.add(alter);
                    return;
                }
                edges.add(i, edge);
            }
        }

        for (int i = edges.size() - 1; i >= 0; --i) {
            ListDG.Edge edge = edges.get(i);
            SQLCreateTableStatement from = (SQLCreateTableStatement) edge.from;
            String fromTableName = from.getName().getSimpleName();
            fromTableName = SQLUtils.normalize(fromTableName).toLowerCase();
            if (referencedTables.containsKey(fromTableName)) {
                SQLAlterTableStatement alter = from.foreignKeyToAlterTable();

                edges.remove(i);
                if (alter != null) {
                    alterList.add(alter);
                }

                Arrays.fill(tops, null);
                tops = new SQLStatement[stmtList.size()];

                dg = new ListDG(stmtList, edges);
                if (dg.topologicalSort(tops)) {
                    for (int j = 0, size = stmtList.size(); j < size; ++j) {
                        SQLStatement stmt = tops[size - j - 1];
                        stmtList.set(j, stmt);
                    }

                    stmtList.addAll(alterList);
                    return;
                }
            }
        }
    }

    /** 按 SQLPropertyExpr、SQLIdentifierExpr 等对象类型分派，相关处理可继续读 setName。 */
    public void simplify() {
        SQLName name = getName();
        if (name instanceof SQLPropertyExpr) {
            String tableName = ((SQLPropertyExpr) name).getName();
            tableName = SQLUtils.normalize(tableName);

            String normalized = SQLUtils.normalize(tableName, dbType);
            if (tableName != normalized) {
                this.setName(normalized);
                name = getName();
            }
        }

        if (name instanceof SQLIdentifierExpr) {
            SQLIdentifierExpr identExpr = (SQLIdentifierExpr) name;
            String tableName = identExpr.getName();
            String normalized = SQLUtils.normalize(tableName, dbType);
            if (normalized != tableName) {
                setName(normalized);
            }
        }

        for (SQLTableElement element : this.tableElementList) {
            if (element instanceof SQLColumnDefinition) {
                SQLColumnDefinition column = (SQLColumnDefinition) element;
                column.simplify();
            } else if (element instanceof SQLConstraint) {
                ((SQLConstraint) element).simplify();
            }
        }
    }

    /** 根据运行时类型分别处理 SQLUniqueConstraint、MySqlTableIndex，对应分支可在此方法中定位。 */
    public boolean apply(SQLDropIndexStatement x) {
        long indexNameHashCode64 = x.getIndexName().nameHashCode64();

        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLUniqueConstraint) {
                SQLUniqueConstraint unique = (SQLUniqueConstraint) e;
                if (unique.getName() != null && unique.getName().nameHashCode64() == indexNameHashCode64) {
                    tableElementList.remove(i);
                    return true;
                }

            } else if (e instanceof MySqlTableIndex) {
                MySqlTableIndex tableIndex = (MySqlTableIndex) e;
                if (SQLUtils.nameEquals(tableIndex.getName(), x.getIndexName())) {
                    tableElementList.remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean apply(SQLCommentStatement x) {
        SQLName on = x.getOn().getName();
        SQLExpr comment = x.getComment();
        if (comment == null) {
            return false;
        }

        SQLCommentStatement.Type type = x.getType();
        if (type == SQLCommentStatement.Type.TABLE) {
            if (!SQLUtils.nameEquals(getName(), on)) {
                return false;
            }

            setComment(comment.clone());

            return true;
        } else if (type == SQLCommentStatement.Type.COLUMN) {
            SQLPropertyExpr propertyExpr = (SQLPropertyExpr) on;
            if (!SQLUtils.nameEquals(getName(), (SQLName) propertyExpr.getOwner())) {
                return false;
            }

            SQLColumnDefinition column
                    = this.findColumn(
                    propertyExpr.nameHashCode64());

            if (column != null) {
                column.setComment(comment.clone());
            }
            return true;
        }

        return false;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    public boolean apply(SQLAlterTableStatement alter) {
        if (!SQLUtils.nameEquals(alter.getName(), this.getName())) {
            return false;
        }

        int applyCount = 0;
        for (SQLAlterTableItem item : alter.getItems()) {
            if (alterApply(item)) {
                applyCount++;
            }
        }

        return applyCount > 0;
    }

    /** 按 SQLAlterTableDropColumnItem、SQLAlterTableAddColumn 等对象类型分派，相关处理可继续读 apply。 */
    protected boolean alterApply(SQLAlterTableItem item) {
        if (item instanceof SQLAlterTableDropColumnItem) {
            return apply((SQLAlterTableDropColumnItem) item);

        } else if (item instanceof SQLAlterTableAddColumn) {
            return apply((SQLAlterTableAddColumn) item);

        } else if (item instanceof SQLAlterTableAddConstraint) {
            return apply((SQLAlterTableAddConstraint) item);

        } else if (item instanceof SQLAlterTableDropPrimaryKey) {
            return apply((SQLAlterTableDropPrimaryKey) item);

        } else if (item instanceof SQLAlterTableDropIndex) {
            return apply((SQLAlterTableDropIndex) item);

        } else if (item instanceof SQLAlterTableDropConstraint) {
            return apply((SQLAlterTableDropConstraint) item);
        } else if (item instanceof SQLAlterTableDropCheck) {
            return apply((SQLAlterTableDropCheck) item);

        } else if (item instanceof SQLAlterTableDropKey) {
            return apply((SQLAlterTableDropKey) item);

        } else if (item instanceof SQLAlterTableDropForeignKey) {
            return apply((SQLAlterTableDropForeignKey) item);

        } else if (item instanceof SQLAlterTableRename) {
            return apply((SQLAlterTableRename) item);

        } else if (item instanceof SQLAlterTableRenameColumn) {
            return apply((SQLAlterTableRenameColumn) item);

        } else if (item instanceof SQLAlterTableAddIndex) {
            return apply((SQLAlterTableAddIndex) item);
        } else if (item instanceof SQLAlterTableTruncatePartition) {
            return apply((SQLAlterTableTruncatePartition) item);
        }

        return false;
    }

    // SQLAlterTableRenameColumn

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    private boolean apply(SQLAlterTableRenameColumn item) {
        int columnIndex = columnIndexOf(item.getColumn());
        if (columnIndex == -1) {
            return false;
        }

        SQLColumnDefinition column = (SQLColumnDefinition) tableElementList.get(columnIndex);
        column.setName(item.getTo().clone());

        return true;
    }

    public boolean renameColumn(String colummName, String newColumnName) {
        if (colummName == null || newColumnName == null || newColumnName.length() == 0) {
            return false;
        }

        int columnIndex = columnIndexOf(new SQLIdentifierExpr(colummName));
        if (columnIndex == -1) {
            return false;
        }

        SQLColumnDefinition column = (SQLColumnDefinition) tableElementList.get(columnIndex);
        column.setName(new SQLIdentifierExpr(newColumnName));

        return true;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    private boolean apply(SQLAlterTableRename item) {
        SQLName name = item.getToName();
        if (name == null) {
            return false;
        }

        this.setName(name.clone());

        return true;
    }

    /** 根据运行时类型分别处理 SQLForeignKeyConstraint，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropForeignKey item) {
        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLForeignKeyConstraint) {
                SQLForeignKeyConstraint fk = (SQLForeignKeyConstraint) e;
                if (SQLUtils.nameEquals(fk.getName(), item.getIndexName())) {
                    tableElementList.remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLUniqueConstraint，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropKey item) {
        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLUniqueConstraint) {
                SQLUniqueConstraint unique = (SQLUniqueConstraint) e;
                if (SQLUtils.nameEquals(unique.getName(), item.getKeyName())) {
                    tableElementList.remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLConstraint，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropConstraint item) {
        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLConstraint) {
                SQLConstraint constraint = (SQLConstraint) e;
                if (SQLUtils.nameEquals(constraint.getName(), item.getConstraintName())) {
                    tableElementList.remove(i);
                    return true;
                }
            }
        }
        return false;
    }
    /** 根据运行时类型分别处理 SQLConstraint，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropCheck item) {
        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLConstraint) {
                SQLConstraint constraint = (SQLConstraint) e;
                if (SQLUtils.nameEquals(constraint.getName(), item.getCheckName())) {
                    tableElementList.remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLUniqueConstraint、MySqlTableIndex，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropIndex item) {
        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLUniqueConstraint) {
                SQLUniqueConstraint unique = (SQLUniqueConstraint) e;
                if (SQLUtils.nameEquals(unique.getName(), item.getIndexName())) {
                    tableElementList.remove(i);
                    return true;
                }

            } else if (e instanceof MySqlTableIndex) {
                MySqlTableIndex tableIndex = (MySqlTableIndex) e;
                if (SQLUtils.nameEquals(tableIndex.getName(), item.getIndexName())) {
                    tableElementList.remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLPrimaryKey，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropPrimaryKey item) {
        for (int i = tableElementList.size() - 1; i >= 0; i--) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLPrimaryKey) {
                tableElementList.remove(i);
                return true;
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLConstraint，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableAddConstraint item) {
        SQLName name = item.getConstraint().getName();
        if (name != null) {
            long nameHashCode = name.nameHashCode64();
            for (int i = tableElementList.size() - 1; i >= 0; i--) {
                SQLTableElement e = tableElementList.get(i);
                if (e instanceof SQLConstraint) {
                    SQLName name1 = ((SQLConstraint) e).getName();
                    if (name1 != null && name1.nameHashCode64() == nameHashCode) {
                        return false;
                    }
                }
            }
        }
        tableElementList.add((SQLTableElement) item.getConstraint());
        return true;
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition、SQLUnique、MySqlTableIndex，对应分支可在此方法中定位。 */
    private boolean apply(SQLAlterTableDropColumnItem item) {
        for (SQLName column : item.getColumns()) {
            String columnName = column.getSimpleName();
            for (int i = tableElementList.size() - 1; i >= 0; --i) {
                SQLTableElement e = tableElementList.get(i);
                if (e instanceof SQLColumnDefinition) {
                    if (SQLUtils.nameEquals(columnName, ((SQLColumnDefinition) e).getName().getSimpleName())) {
                        tableElementList.remove(i);
                    }
                }
            }

            for (int i = tableElementList.size() - 1; i >= 0; --i) {
                SQLTableElement e = tableElementList.get(i);
                if (e instanceof SQLUnique) {
                    SQLUnique unique = (SQLUnique) e;
                    unique.applyDropColumn(column);
                    if (unique.getColumns().isEmpty()) {
                        tableElementList.remove(i);
                    }
                } else if (e instanceof MySqlTableIndex) {
                    MySqlTableIndex index = (MySqlTableIndex) e;
                    index.applyDropColumn(column);
                    if (index.getColumns().isEmpty()) {
                        tableElementList.remove(i);
                    }
                }
            }
        }

        return true;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    protected boolean apply(SQLAlterTableTruncatePartition item) {
        return false;
    }
    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    protected boolean apply(SQLAlterTableAddIndex item) {
        return false;
    }

    /** 按 SQLColumnDefinition 等对象类型分派，相关处理可继续读 columnIndexOf。 */
    private boolean apply(SQLAlterTableAddColumn item) {
        int startIndex = tableElementList.size();
        if (item.isFirst()) {
            startIndex = 0;
        }

        int afterIndex = columnIndexOf(item.getAfterColumn());
        if (afterIndex != -1) {
            startIndex = afterIndex + 1;
        }

        int beforeIndex = columnIndexOf(item.getFirstColumn());
        if (beforeIndex != -1) {
            startIndex = beforeIndex;
        }

        for (int i = 0; i < item.getColumns().size(); i++) {
            SQLColumnDefinition column = item.getColumns().get(i);

            int matchIndex = -1;
            for (int j = 0; j < tableElementList.size(); j++) {
                SQLTableElement element = tableElementList.get(j);

                if (element instanceof SQLColumnDefinition) {
                    if (column.nameHashCode64() == (((SQLColumnDefinition) element)).nameHashCode64()) {
                        matchIndex = j;
                        break;
                    }
                }
            }

            if (matchIndex != -1) {
                return false;
            }

            tableElementList.add(i + startIndex, column);

            column.setParent(this);
        }

        return true;
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition，对应分支可在此方法中定位。 */
    protected int columnIndexOf(SQLName column) {
        if (column == null) {
            return -1;
        }

        String columnName = column.getSimpleName();
        for (int i = tableElementList.size() - 1; i >= 0; --i) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof SQLColumnDefinition) {
                if (SQLUtils.nameEquals(columnName, ((SQLColumnDefinition) e).getName().getSimpleName())) {
                    return i;
                }
            }
        }

        return -1;
    }

    /** 将当前节点内容复制到目标对象，表来源、inherits、查询节点等使用各自的 clone 复制。 */
    public void cloneTo(SQLCreateTableStatement x) {
        x.features = features;

        if (tableSource != null) {
            x.setTableSource(tableSource.clone());
        }

        for (SQLTableElement e : tableElementList) {
            SQLTableElement e2 = e.clone();
            e2.setParent(x);
            x.tableElementList.add(e2);
        }

        for (SQLColumnDefinition e : partitionColumns) {
            SQLColumnDefinition e2 = e.clone();
            e2.setParent(x);
            x.partitionColumns.add(e2);
        }

        if (inherits != null) {
            x.setInherits(inherits.clone());
        }

        if (select != null) {
            x.setSelect(select.clone());
        }

        if (comment != null) {
            x.setComment(comment.clone());
        }

        if (partitionBy != null) {
            x.setPartitionBy(partitionBy.clone());
        }

        if (like != null) {
            x.setLike(like.clone());
        }

        x.compress = compress;
        x.logging = logging;

        if (tablespace != null) {
            x.setTablespace(tablespace.clone());
        }

        if (partitionBy != null) {
            x.setPartitionBy(partitionBy.clone());
        }

        if (localPartitioning != null) {
            x.setLocalPartitioning(localPartitioning.clone());
        }

        if (storedAs != null) {
            x.setStoredAs(storedAs.clone());
        }
        if (storedBy != null) {
            x.setStoredBy(storedBy.clone());
        }

        if (lifeCycle != null) {
            x.setLifeCycle(lifeCycle.clone());
        }

        if (location != null) {
            x.setLocation(location.clone());
        }

        x.onCommitPreserveRows = onCommitPreserveRows;
        x.onCommitDeleteRows = onCommitDeleteRows;

        for (SQLAssignItem item : this.tableOptions) {
            SQLAssignItem item2 = item.clone();
            item2.setParent(item);
            x.tableOptions.add(item2);
        }

//        for (SQLAssignItem item : this.tblProperties) {
//            SQLAssignItem item2 = item.clone();
//            item2.setParent(item);
//            x.tblProperties.add(item2);
//        }

        if (rowFormat != null) {
            x.setRowFormat(rowFormat.clone());
        }

        if (clusteringType != null) {
            x.setClusteringType(clusteringType);
        }

        for (SQLSelectOrderByItem e : clusteredBy) {
            SQLSelectOrderByItem e2 = e.clone();
            e2.setParent(x);
            x.clusteredBy.add(e2);
        }

        for (SQLSelectOrderByItem e : sortedBy) {
            SQLSelectOrderByItem e2 = e.clone();
            e2.setParent(x);
            x.sortedBy.add(e2);
        }

        x.buckets = buckets;
        x.shards = shards;
        x.afterSemi = afterSemi;

    }

    /** 读取替换标志，结果来自当前对象的 replace 字段。 */
    public boolean isReplace() {
        return replace;
    }

    public void setReplace(boolean replace) {
        this.ignore = false;
        this.replace = replace;
    }

    /** 读取 SQLCreateTableStatement 上保存的 ignore 标志。 */
    public boolean isIgnore() {
        return ignore;
    }

    public void setIgnore(boolean ignore) {
        this.replace = false;
        this.ignore = ignore;
    }

    /** 读取 SQLCreateTableStatement 上保存的 single 标志。 */
    public boolean isSingle() {
        return single;
    }

    /** 将 single 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSingle(boolean single) {
        this.single = single;
    }

    /** 取得 storedAs 对应的 SQLExpr 子结构。 */
    public SQLExpr getStoredAs() {
        return storedAs;
    }

    /** 设置 storedAs，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setStoredAs(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedAs = x;
    }

    /** 取得 storedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getStoredBy() {
        return storedBy;
    }

    /** 设置 storedBy，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setStoredBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedBy = x;
    }

    /** 新建 SQLCreateTableStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLCreateTableStatement clone() {
        SQLCreateTableStatement x = new SQLCreateTableStatement(dbType);
        cloneTo(x);
        return x;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, dbType);
    }

    /** 读取 SQLCreateTableStatement 上保存的 onCommitPreserveRows 标志。 */
    public boolean isOnCommitPreserveRows() {
        return onCommitPreserveRows;
    }

    /** 将 onCommitPreserveRows 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnCommitPreserveRows(boolean onCommitPreserveRows) {
        this.onCommitPreserveRows = onCommitPreserveRows;
    }

    // for odps & hive
    /** 由 Feature.External.isEnabled 完成返回值计算。 */
    public boolean isExternal() {
        return Feature.External.isEnabled(features);
    }

    /** 将传入配置转换为 Feature.External.config(this.features, external) 后写入 features。 */
    public void setExternal(boolean external) {
        this.features = Feature.External.config(this.features, external);
    }

    /** 取得 clusteringType 的 ClusteringType 表示，供解析后的节点读取使用。 */
    public ClusteringType getClusteringType() {
        return clusteringType;
    }

    /** 用传入的 ClusteringType 替换当前 ClusteringType 属性引用。 */
    public void setClusteringType(ClusteringType clusteringType) {
        this.clusteringType = clusteringType;
    }

    /** 返回对象持有的 clusteredBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getClusteredBy() {
        return clusteredBy;
    }

    /** 追加 clusteredByItem，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void addClusteredByItem(SQLSelectOrderByItem item) {
        item.setParent(this);
        this.clusteredBy.add(item);
    }

    /** 返回对象持有的 sortedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getSortedBy() {
        return sortedBy;
    }

    /** 追加 sortedByItem，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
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

    /** 返回对象持有的 partitionColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnDefinition> getPartitionColumns() {
        return partitionColumns;
    }

    /** 追加 partitionColumn，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void addPartitionColumn(SQLColumnDefinition column) {
        if (column != null) {
            column.setParent(this);
        }
        this.partitionColumns.add(column);
    }

    /** 返回对象持有的 tableOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getTableOptions() {
        return tableOptions;
    }

    /** 返回对象持有的 tableOptions 集合，调用方取得的是同一个容器引用。 */
    @Deprecated
    public List<SQLAssignItem> getTblProperties() {
        return tableOptions;
    }

    @Deprecated
    public void addTblProperty(String name, SQLExpr value) {
        addOption(name, value);
    }

    /** 取得 rowFormat 对应的 SQLExternalRecordFormat 子结构。 */
    public SQLExternalRecordFormat getRowFormat() {
        return rowFormat;
    }

    /** 设置 rowFormat，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setRowFormat(SQLExternalRecordFormat x) {
        if (x != null) {
            x.setParent(this);
        }
        this.rowFormat = x;
    }

    /** 由 Feature.Dimension.isEnabled 完成返回值计算。 */
    public boolean isDimension() {
        return Feature.Dimension.isEnabled(features);
    }

    /** 将传入配置转换为 Feature.Dimension.config(features, dimension) 后写入 features。 */
    public void setDimension(boolean dimension) {
        this.features = Feature.Dimension.config(features, dimension);
    }

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        assignItem.setParent(this);
        tableOptions.add(assignItem);
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public SQLExpr getOption(String name) {
        if (name == null) {
            return null;
        }

        long hash64 = FnvHash.hashCode64(name);

        for (SQLAssignItem item : tableOptions) {
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    return item.getValue();
                }
            }
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public boolean removeOption(String name) {
        if (name == null) {
            return false;
        }

        long hash64 = FnvHash.hashCode64(name);

        for (int i = tableOptions.size() - 1; i >= 0; i--) {
            SQLAssignItem item = tableOptions.get(i);
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    tableOptions.remove(i);
                    return true;
                }
            }
        }

        return false;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public SQLExpr getTblProperty(String name) {
        if (name == null) {
            return null;
        }

        long hash64 = FnvHash.hashCode64(name);

        for (SQLAssignItem item : tableOptions) {
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    return item.getValue();
                }
            }
        }

        return null;
    }

    /** 按 SQLValuableExpr 等对象类型分派，相关处理可继续读 getOption。 */
    public Object getOptionValue(String name) {
        SQLExpr option = getOption(name);
        if (option instanceof SQLValuableExpr) {
            return ((SQLValuableExpr) option).getValue();
        }

        return null;
    }

    /** 按 SQLValuableExpr 等对象类型分派，相关处理可继续读 getTblProperty。 */
    public Object getTblPropertyValue(String name) {
        SQLExpr option = getTblProperty(name);
        if (option instanceof SQLValuableExpr) {
            return ((SQLValuableExpr) option).getValue();
        }

        return null;
    }

    /** 按 SQLValuableExpr 等对象类型分派，相关处理可继续读 getTblProperty、getOption。 */
    public Object getOptionOrTblPropertyValue(String name) {
        SQLExpr option = getTblProperty(name);

        if (option == null) {
            option = getOption(name);
        }
        if (option instanceof SQLValuableExpr) {
            return ((SQLValuableExpr) option).getValue();
        }

        return null;
    }

    public String getCatalog() {
        return null;
    }

    /** 复用同名重载，实际传入 false。 */
    public boolean containsDuplicateColumnNames() {
        return containsDuplicateColumnNames(false);
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition，对应分支可在此方法中定位。 */
    public boolean containsDuplicateColumnNames(boolean throwException) {
        Map<Long, SQLTableElement> columnMap = new HashMap<Long, SQLTableElement>();

        for (SQLTableElement item : tableElementList) {
            if (item instanceof SQLColumnDefinition) {
                SQLName columnName = ((SQLColumnDefinition) item).getName();
                long nameHashCode64 = columnName.nameHashCode64();
                SQLTableElement old = columnMap.put(nameHashCode64, item);
                if (old != null) {
                    if (throwException) {
                        throw new ParserException("Table contains duplicate column names : "
                                + SQLUtils.normalize(columnName.getSimpleName()));
                    }
                    return true;
                }
            }
        }

        return false;
    }

    /** 返回 DDLObjectType.TABLE 这一固定标识。 */
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.TABLE;
    }

    /** 取得 lifeCycle 对应的 SQLExpr 子结构。 */
    public SQLExpr getLifeCycle() {
        return lifeCycle;
    }

    /** 设置 lifeCycle，并把传入子节点的父引用指向当前 SQLCreateTableStatement，使其能回溯所属语法结构。 */
    public void setLifeCycle(SQLExpr x) {
        if (x instanceof SQLNumberExpr) {
            Number number = ((SQLNumberExpr) x).getNumber();
            if (number instanceof BigDecimal) {
                x = new SQLIntegerExpr(((BigDecimal) number).intValueExact());
            }
        }
        if (x != null) {
            x.setParent(this);
        }
        this.lifeCycle = x;
    }

    /** 列举通用 SQL 节点的 Feature 取值，包括 Temporary、Global、Local 等。 */
    public enum Feature {
        Temporary(1),
        Global(1 << 1),
        Local(1 << 2),
        OrReplace(1 << 3),
        IfNotExists(1 << 4),
        External(1 << 5),
        Transactional(1 << 6),
        Shadow(1 << 7),
        Dimension(1 << 8),
        Set(1 << 9),
        MultiSet(1 << 10),
        Volatile(1 << 11),
        Unlogged(1 << 12);
        public final int mask;

        /** 初始化 Feature，保存 mask。 */
        Feature(int mask) {
            this.mask = mask;
        }

        public boolean isEnabled(long features) {
            return (features & mask) != 0;
        }

        public int config(int features, boolean state) {
            if (state) {
                features |= this.mask;
            } else {
                features &= ~this.mask;
            }

            return features;
        }
    }
}
