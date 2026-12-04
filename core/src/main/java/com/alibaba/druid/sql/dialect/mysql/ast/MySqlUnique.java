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
package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 UNIQUE 语法节点。 */
public class MySqlUnique extends MySqlKey {
    public MySqlUnique() {
    }

    /** 将当前 MySqlUnique 交给 MySqlASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getColumns());
        }
        visitor.endVisit(this);
    }

    /** 新建 MySqlUnique，交给 cloneTo 复制节点内容后返回。 */
    public MySqlUnique clone() {
        MySqlUnique x = new MySqlUnique();
        cloneTo(x);
        return x;
    }

    /** 由 indexDefinition.getDbPartitionBy 完成返回值计算。 */
    public SQLExpr getDbPartitionBy() {
        return indexDefinition.getDbPartitionBy();
    }

    /** 由 indexDefinition.setDbPartitionBy 完成当前操作。 */
    public void setDbPartitionBy(SQLExpr x) {
        indexDefinition.setDbPartitionBy(x);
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
}
