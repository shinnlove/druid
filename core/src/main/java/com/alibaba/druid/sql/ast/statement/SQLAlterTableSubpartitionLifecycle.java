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

import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE SUBPARTITION LIFECYCLE 语法节点，保存 partitionIds、subpartitionLifeCycle。 */
public class SQLAlterTableSubpartitionLifecycle extends SQLObjectImpl implements SQLAlterTableItem {
    private List<SQLIntegerExpr> partitionIds = new ArrayList<SQLIntegerExpr>();
    private List<SQLIntegerExpr> subpartitionLifeCycle = new ArrayList<SQLIntegerExpr>();

    public SQLAlterTableSubpartitionLifecycle() {
    }

    /**
     * 将当前 SQLAlterTableSubpartitionLifecycle 交给 SQLASTVisitor。访问器要求继续时，依次访问 partitionIds、subpartitionLifeCycle，最后回调 endVisit。
     */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partitionIds);
            acceptChild(visitor, subpartitionLifeCycle);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 partitionIds 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIntegerExpr> getPartitionIds() {
        return partitionIds;
    }

    /** 将 partitionIds 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setPartitionIds(List<SQLIntegerExpr> partitionIds) {
        this.partitionIds = partitionIds;
    }

    /** 返回对象持有的 subpartitionLifeCycle 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIntegerExpr> getSubpartitionLifeCycle() {
        return subpartitionLifeCycle;
    }

    /** 将 subpartitionLifeCycle 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setSubpartitionLifeCycle(List<SQLIntegerExpr> subpartitionLifeCycle) {
        this.subpartitionLifeCycle = subpartitionLifeCycle;
    }
}
