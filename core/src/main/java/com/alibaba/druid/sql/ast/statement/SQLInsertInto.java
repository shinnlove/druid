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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement.ValuesClause;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 INSERT INTO 语法节点，保存 insertBeforeComments、表来源、列清单等。 */
public abstract class SQLInsertInto extends SQLStatementImpl implements SQLReplaceable {
    protected List<String> insertBeforeComments;

    protected SQLExprTableSource tableSource;
    protected final List<SQLExpr> columns = new ArrayList<SQLExpr>();
    protected transient String columnsString;
    protected transient long columnsStringHash;
    protected SQLSelect query;
    protected final List<ValuesClause> valuesList = new ArrayList<ValuesClause>();
    protected boolean overwrite;
    protected List<SQLAssignItem> partitions;

    public SQLInsertInto() {
    }

    /** 将当前节点内容复制到目标对象，表来源、列节点、查询主体等使用各自的 clone 复制。 */
    public void cloneTo(SQLInsertInto x) {
        if (tableSource != null) {
            x.setTableSource(tableSource.clone());
        }
        for (SQLExpr column : columns) {
            SQLExpr column2 = column.clone();
            column2.setParent(x);
            x.columns.add(column2);
        }
        if (query != null) {
            x.setQuery(query.clone());
        }
        for (ValuesClause v : valuesList) {
            ValuesClause v2 = v.clone();
            v2.setParent(x);
            x.valuesList.add(v2);
        }

        if (hint != null) {
            x.setHint(hint.clone());
        }

        x.overwrite = overwrite;
        if (partitions != null) {
            for (SQLAssignItem item : partitions) {
                x.addPartition(item.clone());
            }
        }
    }

    public void addInsertBeforeComment(List<String> comments) {
        if (insertBeforeComments == null) {
            insertBeforeComments = new ArrayList<>();
        }

        insertBeforeComments.addAll(comments);
    }

    /** 返回对象持有的 insertBeforeComments 集合，调用方取得的是同一个容器引用。 */
    @SuppressWarnings("unchecked")
    public List<String> getInsertBeforeCommentsDirect() {
        return insertBeforeComments;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i) == expr) {
                target.setParent(this);
                columns.set(i, target);
                return true;
            }
        }

        return false;
    }

    /** 取得提示元素对应的 SQLCommentHint 子结构。 */
    public SQLCommentHint getHint() {
        return hint;
    }

    /** 设置提示元素，并把传入子节点的父引用指向当前 SQLInsertInto，使其能回溯所属语法结构。 */
    public void setHint(SQLCommentHint x) {
        if (x != null) {
            x.setParent(this);
        }
        this.hint = x;
    }

    public abstract SQLInsertInto clone();

    /** 由 tableSource.getAlias 完成返回值计算。 */
    public String getAlias() {
        return tableSource.getAlias();
    }

    /** 复用同名重载，实际传入 alias。 */
    public void setAlias(String alias) {
        this.tableSource.setAlias(alias);
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLInsertInto，使其能回溯所属语法结构。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    public SQLName getTableName() {
        return (SQLName) tableSource.getExpr();
    }

    /** 由 this.setTableSource 完成当前操作。 */
    public void setTableName(SQLName tableName) {
        this.setTableSource(new SQLExprTableSource(tableName));
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(tableName)。 */
    public void setTableSource(SQLName tableName) {
        this.setTableSource(new SQLExprTableSource(tableName));
    }

    /** 取得查询主体对应的 SQLSelect 子结构。 */
    public SQLSelect getQuery() {
        return query;
    }

    /** 复用同名重载，实际传入 new SQLSelect(query)。 */
    public void setQuery(SQLSelectQuery query) {
        this.setQuery(new SQLSelect(query));
    }

    /** 设置查询主体，并把传入子节点的父引用指向当前 SQLInsertInto，使其能回溯所属语法结构。 */
    public void setQuery(SQLSelect query) {
        if (query != null) {
            query.setParent(this);
        }
        this.query = query;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLInsertInto，使其能回溯所属语法结构。 */
    public void addColumn(SQLExpr column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    public ValuesClause getValues() {
        if (valuesList.isEmpty()) {
            return null;
        }
        return valuesList.get(0);
    }

    public void setValues(ValuesClause values) {
        if (valuesList.isEmpty()) {
            valuesList.add(values);
        } else {
            valuesList.set(0, values);
        }
    }

    /** 返回对象持有的 valuesList 集合，调用方取得的是同一个容器引用。 */
    public List<ValuesClause> getValuesList() {
        return valuesList;
    }

    /** 追加 valueCause，并把传入子节点的父引用指向当前 SQLInsertInto，使其能回溯所属语法结构。 */
    public void addValueCause(ValuesClause valueClause) {
        if (valueClause != null) {
            valueClause.setParent(this);
        }
        valuesList.add(valueClause);
    }

    /** 读取 SQLInsertInto 保存的 columnsString 字符串。 */
    public String getColumnsString() {
        return columnsString;
    }

    /** 返回 columnsStringHash 字段，同一属性也由 setColumnsString 访问。 */
    public long getColumnsStringHash() {
        return columnsStringHash;
    }

    public void setColumnsString(String columnsString, long columnsStringHash) {
        this.columnsString = columnsString;
        this.columnsStringHash = columnsStringHash;
    }

    /** 读取 SQLInsertInto 上保存的 overwrite 标志。 */
    public boolean isOverwrite() {
        return overwrite;
    }

    /** 将 overwrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLInsertInto，使其能回溯所属语法结构。 */
    public void addPartition(SQLAssignItem partition) {
        if (partition != null) {
            partition.setParent(this);
        }

        if (partitions == null) {
            partitions = new ArrayList<SQLAssignItem>();
        }

        this.partitions.add(partition);
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

}
