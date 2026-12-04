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

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLIndex;
import com.alibaba.druid.sql.ast.SQLIndexDefinition;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLPartitionBy;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObject;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/** mysql 方言的 TABLE INDEX 语法节点，保存索引定义。 */
public class MySqlTableIndex extends SQLConstraintImpl implements SQLTableElement, SQLIndex, MySqlObject {
    private SQLIndexDefinition indexDefinition = new SQLIndexDefinition();

    public MySqlTableIndex() {
        indexDefinition.setParent(this);
    }

    /** 取得索引定义对应的 SQLIndexDefinition 子结构。 */
    public SQLIndexDefinition getIndexDefinition() {
        return indexDefinition;
    }

    /** 由 indexDefinition.getName 完成返回值计算。 */
    public SQLName getName() {
        return indexDefinition.getName();
    }

    /** 由 indexDefinition.getType 完成返回值计算。 */
    public String getIndexType() {
        return indexDefinition.getType();
    }

    /** 由 indexDefinition.setType 完成当前操作。 */
    public void setIndexType(String indexType) {
        indexDefinition.setType(indexType);
    }

    /** 由 indexDefinition.setName 完成当前操作。 */
    public void setName(SQLName name) {
        indexDefinition.setName(name);
    }

    /** 由 indexDefinition.getColumns 完成返回值计算。 */
    public List<SQLSelectOrderByItem> getColumns() {
        return indexDefinition.getColumns();
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 MySqlTableIndex，使其能回溯所属语法结构。 */
    public void addColumn(SQLSelectOrderByItem column) {
        if (column != null) {
            column.setParent(this);
        }
        this.indexDefinition.getColumns().add(column);
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    public void accept0(SQLASTVisitor visitor) {
        accept0((MySqlASTVisitor) visitor);
    }

    /** 将当前 MySqlTableIndex 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (indexDefinition.getName() != null) {
                indexDefinition.getName().accept(visitor);
            }

            for (int i = 0; i < indexDefinition.getColumns().size(); i++) {
                final SQLSelectOrderByItem item = indexDefinition.getColumns().get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }

            for (int i = 0; i < indexDefinition.getCovering().size(); i++) {
                final SQLName item = indexDefinition.getCovering().get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 新建 MySqlTableIndex，交给 cloneTo 复制节点内容后返回。 */
    public MySqlTableIndex clone() {
        MySqlTableIndex x = new MySqlTableIndex();
        indexDefinition.cloneTo(x.indexDefinition);
        return x;
    }

    /** 按 SQLName、SQLMethodInvokeExpr 等对象类型分派，相关处理可继续读 getColumns。 */
    public boolean applyColumnRename(SQLName columnName, SQLColumnDefinition to) {
        for (SQLSelectOrderByItem orderByItem : getColumns()) {
            SQLExpr expr = orderByItem.getExpr();
            if (expr instanceof SQLName
                    && SQLUtils.nameEquals((SQLName) expr, columnName)) {
                orderByItem.setExpr(to.getName().clone());
                return true;
            }

            if (expr instanceof SQLMethodInvokeExpr
                    && SQLUtils.nameEquals(((SQLMethodInvokeExpr) expr).getMethodName(), columnName.getSimpleName())) {
                // More complex when with key length.
                if (1 == ((SQLMethodInvokeExpr) expr).getArguments().size() &&
                        ((SQLMethodInvokeExpr) expr).getArguments().get(0) instanceof SQLIntegerExpr) {
                    if (to.getDataType().hasKeyLength() &&
                            1 == to.getDataType().getArguments().size() &&
                            to.getDataType().getArguments().get(0) instanceof SQLIntegerExpr) {
                        int newKeyLength = ((SQLIntegerExpr) to.getDataType().getArguments().get(0)).getNumber().intValue();
                        int oldKeyLength = ((SQLIntegerExpr) ((SQLMethodInvokeExpr) expr).getArguments().get(0)).getNumber().intValue();
                        if (newKeyLength > oldKeyLength) {
                            // Change name and keep key length.
                            ((SQLMethodInvokeExpr) expr).setMethodName(to.getName().getSimpleName());
                            return true;
                        }
                    }
                    // Remove key length.
                    orderByItem.setExpr(to.getName().clone());
                    return true;
                }
            }
        }
        return false;
    }

    /** 根据运行时类型分别处理 SQLName、SQLMethodInvokeExpr，对应分支可在此方法中定位。 */
    public boolean applyDropColumn(SQLName columnName) {
        for (int i = indexDefinition.getColumns().size() - 1; i >= 0; i--) {
            SQLExpr expr = indexDefinition.getColumns().get(i).getExpr();
            if (expr instanceof SQLName
                    && SQLUtils.nameEquals((SQLName) expr, columnName)) {
                indexDefinition.getColumns().remove(i);
                return true;
            }
            if (expr instanceof SQLMethodInvokeExpr
                    && SQLUtils.nameEquals(((SQLMethodInvokeExpr) expr).getMethodName(), columnName.getSimpleName())) {
                indexDefinition.getColumns().remove(i);
                return true;
            }
        }
        return false;
    }

    /** 由 indexDefinition.addOption 完成当前操作。 */
    public void addOption(String name, SQLExpr value) {
        indexDefinition.addOption(name, value);
    }

    /** 由 indexDefinition.getOption 完成返回值计算。 */
    public SQLExpr getOption(String name) {
        return indexDefinition.getOption(name);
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

    /** 由 indexDefinition.getCompatibleOptions 完成返回值计算。 */
    public List<SQLAssignItem> getOptions() {
        return indexDefinition.getCompatibleOptions();
    }

    /** 由 indexDefinition.getOptions 完成返回值计算。 */
    public SQLExpr getComment() {
        return indexDefinition.getOptions().getComment();
    }

    /** 由 this.indexDefinition.getOptions 完成当前操作。 */
    public void setComment(SQLExpr x) {
        this.indexDefinition.getOptions().setComment(x);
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

    /** 由 indexDefinition.setCovering 完成当前操作。 */
    public void setCovering(List<SQLName> covering) {
        indexDefinition.setCovering(covering);
    }

    /** 由 this.indexDefinition.isGlobal 完成返回值计算。 */
    public boolean isGlobal() {
        return this.indexDefinition.isGlobal();
    }

    /** 复用同名重载，实际传入 global。 */
    public void setGlobal(boolean global) {
        this.indexDefinition.setGlobal(global);
    }

    /** 由 this.indexDefinition.isLocal 完成返回值计算。 */
    public boolean isLocal() {
        return this.indexDefinition.isLocal();
    }

    /** 复用同名重载，实际传入 local。 */
    public void setLocal(boolean local) {
        this.indexDefinition.setLocal(local);
    }

    /** 由 indexDefinition.getCovering 完成返回值计算。 */
    @Override
    public List<SQLName> getCovering() {
        return indexDefinition.getCovering();
    }

    /** 由 indexDefinition.getIndexAnalyzerName 完成返回值计算。 */
    public SQLName getIndexAnalyzerName() {
        return indexDefinition.getIndexAnalyzerName();
    }

    /** 复用同名重载，实际传入 indexAnalyzerName。 */
    public void setIndexAnalyzerName(SQLName indexAnalyzerName) {
        this.indexDefinition.setIndexAnalyzerName(indexAnalyzerName);
    }

    /** 由 indexDefinition.getQueryAnalyzerName 完成返回值计算。 */
    public SQLName getQueryAnalyzerName() {
        return indexDefinition.getQueryAnalyzerName();
    }

    /** 复用同名重载，实际传入 queryAnalyzerName。 */
    public void setQueryAnalyzerName(SQLName queryAnalyzerName) {
        this.indexDefinition.setQueryAnalyzerName(queryAnalyzerName);
    }

    /** 复用同名重载，实际传入 sqlPartitioning。 */
    public void setPartitioning(SQLPartitionBy sqlPartitioning) {
        this.indexDefinition.setPartitioning(sqlPartitioning);
    }

    /** 由 this.indexDefinition.getPartitioning 完成返回值计算。 */
    public SQLPartitionBy getPartitioning() {
        return this.indexDefinition.getPartitioning();
    }

    /** 由 indexDefinition.getWithDicName 完成返回值计算。 */
    public SQLName getWithDicName() {
        return indexDefinition.getWithDicName();
    }

    /** 复用同名重载，实际传入 withDicName。 */
    public void setWithDicName(SQLName withDicName) {
        this.indexDefinition.setWithDicName(withDicName);
    }

    /** 由 indexDefinition.getAnalyzerName 完成返回值计算。 */
    public SQLName getAnalyzerName() {
        return indexDefinition.getAnalyzerName();
    }

    /** 复用同名重载，实际传入 analyzerName。 */
    public void setAnalyzerName(SQLName analyzerName) {
        this.indexDefinition.setAnalyzerName(analyzerName);
    }
}
