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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE EXCHANGE PARTITION 语法节点，保存分区清单、表节点、validation。 */
public class SQLAlterTableExchangePartition extends SQLObjectImpl implements SQLAlterTableItem {
    private List<SQLExpr> partitions = new ArrayList<SQLExpr>();
    private SQLExprTableSource table;
    private Boolean validation;

    public SQLAlterTableExchangePartition() {
    }

    /** 将当前 SQLAlterTableExchangePartition 交给 SQLASTVisitor。访问器要求继续时，依次访问分区清单、表节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partitions);
            acceptChild(visitor, table);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartitions() {
        return partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLAlterTableExchangePartition，使其能回溯所属语法结构。 */
    public void addPartition(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitions.add(x);
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(x)。 */
    public void setTable(SQLName x) {
        setTable(new SQLExprTableSource(x));
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLAlterTableExchangePartition，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 将 validation 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setValidation(boolean validation) {
        this.validation = validation;
    }

    /** 读取 SQLAlterTableExchangePartition 上保存的 validation 标志。 */
    public Boolean getValidation() {
        return validation;
    }
}
