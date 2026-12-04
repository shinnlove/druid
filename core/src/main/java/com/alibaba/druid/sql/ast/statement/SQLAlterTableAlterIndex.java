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
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlKey;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlTableIndex;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/** 通用 SQL 的 ALTER TABLE ALTER INDEX 语法节点，保存索引定义。 */
public class SQLAlterTableAlterIndex extends SQLObjectImpl implements SQLAlterTableItem, SQLIndex {
    private SQLIndexDefinition indexDefinition = new SQLIndexDefinition();

    public SQLAlterTableAlterIndex() {
        indexDefinition.setParent(this);
    }

    /** 取得索引定义对应的 SQLIndexDefinition 子结构。 */
    public SQLIndexDefinition getIndexDefinition() {
        return indexDefinition;
    }

    /** 将当前 SQLAlterTableAlterIndex 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (indexDefinition.getName() != null) {
                indexDefinition.getName().accept(visitor);
            }

            for (int i = 0; i < getColumns().size(); i++) {
                final SQLSelectOrderByItem item = getColumns().get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }
            for (int i = 0; i < getCovering().size(); i++) {
                final SQLName item = getCovering().get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 由 indexDefinition.getType 完成返回值计算。 */
    public boolean isUnique() {
        return indexDefinition.getType() != null && indexDefinition.getType().equalsIgnoreCase("UNIQUE");
    }

    /** 由 indexDefinition.setType 完成当前操作。 */
    public void setUnique(boolean unique) {
        indexDefinition.setType("UNIQUE");
    }

    /** 由 indexDefinition.getColumns 完成返回值计算。 */
    public List<SQLSelectOrderByItem> getItems() {
        return indexDefinition.getColumns();
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLAlterTableAlterIndex，使其能回溯所属语法结构。 */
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
        if (indexDefinition.hasOptions()) {
            return indexDefinition.getOptions().getIndexType();
        }
        return null;
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setUsing(String using) {
        indexDefinition.getOptions().setIndexType(using);
    }

    /** 由 indexDefinition.isKey 完成返回值计算。 */
    public boolean isKey() {
        return indexDefinition.isKey();
    }

    /** 由 indexDefinition.setKey 完成当前操作。 */
    public void setKey(boolean key) {
        indexDefinition.setKey(key);
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(MySqlTableIndex x) {
        indexDefinition.cloneTo(x.getIndexDefinition());
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(MySqlKey x) {
        indexDefinition.cloneTo(x.getIndexDefinition());
    }

    public SQLExpr getComment() {
        if (indexDefinition.hasOptions()) {
            return indexDefinition.getOptions().getComment();
        }
        return null;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLAlterTableAlterIndex，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        indexDefinition.getOptions().setComment(comment);
    }

    public SQLExpr getKeyBlockSize() {
        if (indexDefinition.hasOptions()) {
            return indexDefinition.getOptions().getKeyBlockSize();
        }
        return null;
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setKeyBlockSize(SQLExpr keyBlockSize) {
        indexDefinition.getOptions().setKeyBlockSize(keyBlockSize);
    }

    public String getParserName() {
        if (indexDefinition.hasOptions()) {
            return indexDefinition.getOptions().getParserName();
        }
        return null;
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setParserName(String parserName) {
        indexDefinition.getOptions().setParserName(parserName);
    }

    /** 由 indexDefinition.isHashMapType 完成返回值计算。 */
    public boolean isHashMapType() {
        return indexDefinition.isHashMapType();
    }

    /** 由 indexDefinition.setHashMapType 完成当前操作。 */
    public void setHashMapType(boolean hashMapType) {
        indexDefinition.setHashMapType(hashMapType);
    }

    /** 由 indexDefinition.getOption 完成返回值计算。 */
    protected SQLExpr getOption(long hash64) {
        return indexDefinition.getOption(hash64);
    }

    /** 由 indexDefinition.getDistanceMeasure 完成返回值计算。 */
    public String getDistanceMeasure() {
        return indexDefinition.getDistanceMeasure();
    }

    /** 由 indexDefinition.getAlgorithm 完成返回值计算。 */
    public String getAlgorithm() {
        return indexDefinition.getAlgorithm();
    }

    /** 由 indexDefinition.addOption 完成当前操作。 */
    public void addOption(String name, SQLExpr value) {
        indexDefinition.addOption(name, value);
    }

    /** 由 indexDefinition.getCompatibleOptions 完成返回值计算。 */
    public List<SQLAssignItem> getOptions() {
        return indexDefinition.getCompatibleOptions();
    }

    /** 由 indexDefinition.isGlobal 完成返回值计算。 */
    public boolean isGlobal() {
        return indexDefinition.isGlobal();
    }

    /** 由 indexDefinition.setGlobal 完成当前操作。 */
    public void setGlobal(boolean global) {
        indexDefinition.setGlobal(global);
    }

    /** 由 indexDefinition.getDbPartitionBy 完成返回值计算。 */
    public SQLExpr getDbPartitionBy() {
        return indexDefinition.getDbPartitionBy();
    }

    /** 由 indexDefinition.setDbPartitionBy 完成当前操作。 */
    public void setDbPartitionBy(SQLExpr x) {
        indexDefinition.setDbPartitionBy(x);
    }

    /** 由 indexDefinition.getTbPartitionBy 完成返回值计算。 */
    public SQLExpr getTablePartitionBy() {
        return indexDefinition.getTbPartitionBy();
    }

    /** 由 indexDefinition.setTbPartitionBy 完成当前操作。 */
    public void setTablePartitionBy(SQLExpr x) {
        indexDefinition.setTbPartitionBy(x);
    }

    /** 由 indexDefinition.getTbPartitions 完成返回值计算。 */
    public SQLExpr getTablePartitions() {
        return indexDefinition.getTbPartitions();
    }

    /** 由 indexDefinition.setTbPartitions 完成当前操作。 */
    public void setTablePartitions(SQLExpr x) {
        indexDefinition.setTbPartitions(x);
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
}
