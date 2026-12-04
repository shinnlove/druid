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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlKey;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlUnique;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.MySqlExprImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlShowColumnOutpuVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** mysql 方言的 CREATE TABLE 语句节点，保存提示列表、optionHints、表组等。 */
public class MySqlCreateTableStatement extends SQLCreateTableStatement implements MySqlStatement {
    private List<SQLCommentHint> hints = new ArrayList<SQLCommentHint>();
    private List<SQLCommentHint> optionHints = new ArrayList<SQLCommentHint>();
    private SQLName tableGroup;
    //for drds
    protected SQLExpr dbPartitionBy;
    //for drds
    protected SQLExpr dbPartitions;
    //for drds
    protected SQLExpr tablePartitionBy;
    //for drds
    protected SQLExpr tablePartitions;
    //for drds
    protected MySqlExtPartition exPartition;
    // for ads
    protected SQLName storedBy;
    // for ads
    protected SQLName distributeByType;
    protected List<SQLName> distributeBy = new ArrayList<SQLName>();
    protected boolean isBroadCast;
    // for ads
    protected Map<String, SQLName> with = new HashMap<String, SQLName>(3);

    protected SQLStatement withSelect;
    // adb
    protected SQLName archiveBy;
    protected Boolean withData;

    protected Boolean single;

    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlCreateTableStatement() {
        super(DbType.mysql);
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 取得 withSelect 对应的 SQLStatement 子结构。 */
    public SQLStatement getWithSelect() {
        return withSelect;
    }

    /** 把传入的 SQLStatement 直接保存为 withSelect。 */
    public void setWithSelect(SQLStatement withSelect) {
        this.withSelect = withSelect;
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    @Deprecated
    public SQLSelect getQuery() {
        return select;
    }

    /** 把传入的 SQLSelect 直接保存为查询节点。 */
    @Deprecated
    public void setQuery(SQLSelect query) {
        this.select = query;
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 MySqlCreateTableStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < hints.size(); i++) {
                final SQLCommentHint hint = hints.get(i);
                if (hint != null) {
                    hint.accept(visitor);
                }
            }

            if (tableSource != null) {
                tableSource.accept(visitor);
            }

            for (int i = 0; i < tableElementList.size(); i++) {
                final SQLTableElement element = tableElementList.get(i);
                if (element != null) {
                    element.accept(visitor);
                }
            }

            if (like != null) {
                like.accept(visitor);
            }

            if (select != null) {
                select.accept(visitor);
            }
            if (withSelect != null) {
                withSelect.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** mysql 方言的 TABLE SPACE OPTION 语法节点，保存名称节点、存储设置。 */
    public static class TableSpaceOption extends MySqlExprImpl {
        private SQLName name;
        private SQLExpr storage;

        /** 取得名称节点对应的 SQLName 子结构。 */
        public SQLName getName() {
            return name;
        }

        /** 设置名称节点，并把传入子节点的父引用指向当前 TableSpaceOption，使其能回溯所属语法结构。 */
        public void setName(SQLName name) {
            if (name != null) {
                name.setParent(this);
            }
            this.name = name;
        }

        /** 取得存储设置对应的 SQLExpr 子结构。 */
        public SQLExpr getStorage() {
            return storage;
        }

        /** 设置存储设置，并把传入子节点的父引用指向当前 TableSpaceOption，使其能回溯所属语法结构。 */
        public void setStorage(SQLExpr storage) {
            if (storage != null) {
                storage.setParent(this);
            }
            this.storage = storage;
        }

        /** 将当前 TableSpaceOption 交给 MySqlASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, getName());
                acceptChild(visitor, getStorage());
            }
            visitor.endVisit(this);
        }

        /** 构造 TableSpaceOption 的副本，名称节点、存储设置使用各自的 clone 复制。 */
        public TableSpaceOption clone() {
            TableSpaceOption x = new TableSpaceOption();

            if (name != null) {
                x.setName(name.clone());
            }

            if (storage != null) {
                x.setStorage(storage.clone());
            }

            return x;
        }

        /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
        @Override
        public List<SQLObject> getChildren() {
            return null;
        }

    }

    /** 返回对象持有的 optionHints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getOptionHints() {
        return optionHints;
    }

    /** 将 optionHints 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setOptionHints(List<SQLCommentHint> optionHints) {
        this.optionHints = optionHints;
    }

    /** 取得表组对应的 SQLName 子结构。 */
    public SQLName getTableGroup() {
        return tableGroup;
    }

    /** 把传入的 SQLName 直接保存为表组。 */
    public void setTableGroup(SQLName tableGroup) {
        this.tableGroup = tableGroup;
    }

    public void setTableGroup(String tableGroup) {
        if (StringUtils.isEmpty(tableGroup)) {
            this.tableGroup = null;
        } else {
            this.tableGroup = new SQLIdentifierExpr(tableGroup);
        }
    }

    @Override
    public void simplify() {
        tableOptions.clear();
//        tblProperties.clear();
        super.simplify();
    }

    /** 由 this.accept 完成当前操作。 */
    public void showColumns(StringBuilder out) throws IOException {
        this.accept(new MySqlShowColumnOutpuVisitor(out));
    }

    /** 按 MySqlKey 等对象类型分派，相关处理可继续读 getTableElementList。 */
    public List<MySqlKey> getMysqlKeys() {
        List<MySqlKey> mySqlKeys = new ArrayList<MySqlKey>();
        for (SQLTableElement element : this.getTableElementList()) {
            if (element instanceof MySqlKey) {
                mySqlKeys.add((MySqlKey) element);
            }
        }
        return mySqlKeys;
    }

    /** 按 MySqlTableIndex 等对象类型分派，相关处理可继续读 getTableElementList。 */
    public List<MySqlTableIndex> getMysqlIndexes() {
        List<MySqlTableIndex> indexList = new ArrayList<MySqlTableIndex>();
        for (SQLTableElement element : this.getTableElementList()) {
            if (element instanceof MySqlTableIndex) {
                indexList.add((MySqlTableIndex) element);
            }
        }
        return indexList;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    public boolean apply(MySqlRenameTableStatement x) {
        for (MySqlRenameTableStatement.Item item : x.getItems()) {
            if (apply(item)) {
                return true;
            }
        }

        return false;
    }

    /** 按 MySqlAlterTableAlterColumn、MySqlAlterTableChangeColumn 等对象类型分派，相关处理可继续读 apply。 */
    protected boolean alterApply(SQLAlterTableItem item) {
        if (item instanceof MySqlAlterTableAlterColumn) {
            return apply((MySqlAlterTableAlterColumn) item);

        } else if (item instanceof MySqlAlterTableChangeColumn) {
            return apply((MySqlAlterTableChangeColumn) item);

        } else if (item instanceof SQLAlterCharacter) {
            return apply((SQLAlterCharacter) item);

        } else if (item instanceof MySqlAlterTableModifyColumn) {
            return apply((MySqlAlterTableModifyColumn) item);

        } else if (item instanceof MySqlAlterTableOption) {
            return apply((MySqlAlterTableOption) item);
        }

        return super.alterApply(item);
    }

    /** 根据运行时类型分别处理 MySqlTableIndex，对应分支可在此方法中定位。 */
    public boolean apply(SQLAlterTableAddIndex item) {
        SQLName name = item.getIndexDefinition().getName();
        if (name != null) {
            long nameHashCode = name.nameHashCode64();
            for (int i = 0; i < tableElementList.size(); i++) {
                SQLTableElement e = tableElementList.get(i);
                if (e instanceof MySqlTableIndex) {
                    SQLName name1 = ((MySqlTableIndex) e).getName();
                    if (name1 != null && name1.nameHashCode64() == nameHashCode) {
                        return false;
                    }
                }
            }
        }

        if (item.isUnique()) {
            MySqlUnique x = new MySqlUnique();
            item.cloneTo(x);
            x.setParent(this);
            this.tableElementList.add(x);
            return true;
        }

        if (item.isKey()) {
            MySqlKey x = new MySqlKey();
            item.cloneTo(x);
            x.setParent(this);
            this.tableElementList.add(x);
            return true;
        }

        MySqlTableIndex x = new MySqlTableIndex();
        item.cloneTo(x);
        x.setParent(this);
        this.tableElementList.add(x);
        return true;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    public boolean apply(MySqlAlterTableOption item) {
        addOption(item.getName(), (SQLExpr) item.getValue());
        return true;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    public boolean apply(SQLAlterCharacter item) {
        SQLExpr charset = item.getCharacterSet();
        if (charset != null) {
            addOption("CHARACTER SET", charset);
        }

        SQLExpr collate = item.getCollate();
        if (collate != null) {
            addOption("COLLATE", collate);
        }
        return true;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    public boolean apply(MySqlRenameTableStatement.Item item) {
        if (!SQLUtils.nameEquals((SQLName) item.getName(), this.getName())) {
            return false;
        }
        this.setName((SQLName) item.getTo().clone());
        return true;
    }

    /** 本方法向 alterApply 等本类调用点返回 boolean。 */
    public boolean apply(MySqlAlterTableAlterColumn x) {
        int columnIndex = columnIndexOf(x.getColumn());
        if (columnIndex == -1) {
            return false;
        }

        SQLExpr defaultExpr = x.getDefaultExpr();
        SQLColumnDefinition column = (SQLColumnDefinition) tableElementList.get(columnIndex);

        if (x.isDropDefault()) {
            column.setDefaultExpr(null);
        } else if (defaultExpr != null) {
            column.setDefaultExpr(defaultExpr);
        }

        return true;
    }

    /** 按 MySqlTableIndex、SQLUnique 等对象类型分派，相关处理可继续读 columnIndexOf。 */
    public boolean apply(MySqlAlterTableChangeColumn item) {
        SQLName columnName = item.getColumnName();
        int columnIndex = columnIndexOf(columnName);
        if (columnIndex == -1) {
            return false;
        }

        int afterIndex = columnIndexOf(item.getAfterColumn());
        int beforeIndex = columnIndexOf(item.getFirstColumn());

        int insertIndex = -1;
        if (beforeIndex != -1) {
            insertIndex = beforeIndex;
        } else if (afterIndex != -1) {
            insertIndex = afterIndex + 1;
        } else if (item.isFirst()) {
            insertIndex = 0;
        }

        SQLColumnDefinition column = item.getNewColumnDefinition().clone();
        column.setParent(this);
        if (insertIndex == -1 || insertIndex == columnIndex) {
            tableElementList.set(columnIndex, column);
        } else {
            if (insertIndex > columnIndex) {
                tableElementList.add(insertIndex, column);
                tableElementList.remove(columnIndex);
            } else {
                tableElementList.remove(columnIndex);
                tableElementList.add(insertIndex, column);
            }
        }

        for (int i = 0; i < tableElementList.size(); i++) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof MySqlTableIndex) {
                ((MySqlTableIndex) e).applyColumnRename(columnName, column);
            } else if (e instanceof SQLUnique) {
                SQLUnique unique = (SQLUnique) e;
                unique.applyColumnRename(columnName, column);
            }
        }

        return true;
    }

    /** 按 MySqlTableIndex、SQLUnique 等对象类型分派，相关处理可继续读 columnIndexOf。 */
    public boolean apply(MySqlAlterTableModifyColumn item) {
        SQLColumnDefinition column = item.getNewColumnDefinition().clone();
        SQLName columnName = column.getName();

        int columnIndex = columnIndexOf(columnName);
        if (columnIndex == -1) {
            return false;
        }

        int afterIndex = columnIndexOf(item.getAfterColumn());
        int beforeIndex = columnIndexOf(item.getFirstColumn());

        int insertIndex = -1;
        if (beforeIndex != -1) {
            insertIndex = beforeIndex;
        } else if (afterIndex != -1) {
            insertIndex = afterIndex + 1;
        }

        if (item.isFirst()) {
            insertIndex = 0;
        }

        column.setParent(this);
        if (insertIndex == -1 || insertIndex == columnIndex) {
            tableElementList.set(columnIndex, column);
            return true;
        } else {
            if (insertIndex > columnIndex) {
                tableElementList.add(insertIndex, column);
                tableElementList.remove(columnIndex);
            } else {
                tableElementList.remove(columnIndex);
                tableElementList.add(insertIndex, column);
            }
        }

        // Check key length like change.
        // Just old name -> old name.
        for (int i = 0; i < tableElementList.size(); i++) {
            SQLTableElement e = tableElementList.get(i);
            if (e instanceof MySqlTableIndex) {
                ((MySqlTableIndex) e).applyColumnRename(columnName, column);
            } else if (e instanceof SQLUnique) {
                SQLUnique unique = (SQLUnique) e;
                unique.applyColumnRename(columnName, column);
            }
        }

        return true;
    }

    /** 将当前节点内容复制到目标对象，分区子句、localPartitioning、提示元素等使用各自的 clone 复制。 */
    public void cloneTo(MySqlCreateTableStatement x) {
        super.cloneTo(x);
        if (partitionBy != null) {
            x.setPartitionBy(partitionBy.clone());
        }
        if (localPartitioning != null) {
            x.setLocalPartitioning(localPartitioning.clone());
        }
        for (SQLCommentHint hint : hints) {
            SQLCommentHint h2 = hint.clone();
            h2.setParent(x);
            x.hints.add(h2);
        }
        for (SQLCommentHint hint : optionHints) {
            SQLCommentHint h2 = hint.clone();
            h2.setParent(x);
            x.optionHints.add(h2);
        }
        if (like != null) {
            x.setLike(like.clone());
        }
        if (tableGroup != null) {
            x.setTableGroup(tableGroup.clone());
        }

        if (dbPartitionBy != null) {
            x.setDbPartitionBy(dbPartitionBy.clone());
        }

        if (dbPartitions != null) {
            x.setDbPartitionBy(dbPartitions.clone());
        }

        if (tablePartitionBy != null) {
            x.setTablePartitionBy(tablePartitionBy.clone());
        }

        if (tablePartitions != null) {
            x.setTablePartitions(tablePartitions.clone());
        }

        if (exPartition != null) {
            x.setExPartition(exPartition.clone());
        }

        if (archiveBy != null) {
            x.setArchiveBy(archiveBy.clone());
        }

        if (distributeByType != null) {
            x.setDistributeByType(distributeByType.clone());
        }

        if (distributeByType != null) {
            for (SQLName sqlName : distributeBy) {
                x.getDistributeBy().add(sqlName.clone());
            }
        }

        if (single != null) {
            x.setSingle(single);
        }

    }

    /** 新建 MySqlCreateTableStatement，交给 cloneTo 复制节点内容后返回。 */
    public MySqlCreateTableStatement clone() {
        MySqlCreateTableStatement x = new MySqlCreateTableStatement();
        cloneTo(x);
        return x;
    }

    /** 取得 dbPartitionBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getDbPartitionBy() {
        return dbPartitionBy;
    }

    /** 设置 dbPartitionBy，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setDbPartitionBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dbPartitionBy = x;
    }

    /** 取得 tablePartitionBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getTablePartitionBy() {
        return tablePartitionBy;
    }

    /** 设置 tablePartitionBy，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setTablePartitionBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.tablePartitionBy = x;
    }

    /** 取得 distributeByType 对应的 SQLName 子结构。 */
    public SQLName getDistributeByType() {
        return distributeByType;
    }

    /** 把传入的 SQLName 直接保存为 distributeByType。 */
    public void setDistributeByType(SQLName distributeByType) {
        this.distributeByType = distributeByType;
    }

    /** 返回对象持有的 distributeBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getDistributeBy() {
        return distributeBy;
    }

    /** 取得 tablePartitions 对应的 SQLExpr 子结构。 */
    public SQLExpr getTbpartitions() {
        return tablePartitions;
    }

    /** 取得 tablePartitions 对应的 SQLExpr 子结构。 */
    public SQLExpr getTablePartitions() {
        return tablePartitions;
    }

    /** 把传入的 SQLExpr 直接保存为 tablePartitions。 */
    public void setTablePartitions(SQLExpr x) {
        this.tablePartitions = x;
    }

    /** 取得 dbPartitions 对应的 SQLExpr 子结构。 */
    public SQLExpr getDbpartitions() {
        return dbPartitions;
    }

    /** 设置 dbPartitions，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setDbPartitions(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dbPartitions = x;
    }

    /** 取得 exPartition 对应的 MySqlExtPartition 子结构。 */
    public MySqlExtPartition getExtPartition() {
        return exPartition;
    }

    /** 设置 exPartition，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setExPartition(MySqlExtPartition x) {
        if (x != null) {
            x.setParent(this);
        }
        this.exPartition = x;
    }

    /** 取得 dbPartitions 对应的 SQLExpr 子结构。 */
    public SQLExpr getDbPartitions() {
        return dbPartitions;
    }

    /** 取得 storedBy 对应的 SQLName 子结构。 */
    public SQLName getStoredBy() {
        return storedBy;
    }

    /** 把传入的 SQLName 直接保存为 storedBy。 */
    public void setStoredBy(SQLName storedBy) {
        this.storedBy = storedBy;
    }

    /** 返回对象持有的 with 映射，调用方取得的是同一个容器引用。 */
    public Map<String, SQLName> getWith() {
        return with;
    }

    /** 读取 MySqlCreateTableStatement 上保存的 isBroadCast 标志。 */
    public boolean isBroadCast() {
        return isBroadCast;
    }

    /** 将 isBroadCast 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBroadCast(boolean broadCast) {
        isBroadCast = broadCast;
    }

    /** 取得 archiveBy 对应的 SQLName 子结构。 */
    public SQLName getArchiveBy() {
        return archiveBy;
    }

    /** 把传入的 SQLName 直接保存为 archiveBy。 */
    public void setArchiveBy(SQLName archiveBy) {
        this.archiveBy = archiveBy;
    }

    /** 读取 MySqlCreateTableStatement 上保存的 withData 标志。 */
    public Boolean getWithData() {
        return withData;
    }

    /** 将 withData 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithData(Boolean withData) {
        this.withData = withData;
    }

    public SQLExpr getEngine() {
        return getOption("ENGINE");
    }

    /** 设置存储引擎，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setEngine(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        addOption("ENGINE", x);
    }

    /** 设置 pageChecksum，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setPageChecksum(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        addOption("PAGE_CHECKSUM", x);
    }

    /** 设置 transactional，并把传入子节点的父引用指向当前 MySqlCreateTableStatement，使其能回溯所属语法结构。 */
    public void setTransactional(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        addOption("TRANSACTIONAL", x);
    }

    /** 读取 MySqlCreateTableStatement 上保存的 single 标志。 */
    public Boolean getSingle() {
        return single;
    }

    /** 将 single 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSingle(Boolean single) {
        this.single = single;
    }
}
