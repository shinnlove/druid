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

/** 通用 SQL 的 ALTER TABLE SUBPARTITION AVAILABLE PARTITION NUM 语法节点，保存数值。 */
public class SQLAlterTableSubpartitionAvailablePartitionNum extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLIntegerExpr number;

    /** 取得数值对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getNumber() {
        return number;
    }

    /** 设置数值，并把传入子节点的父引用指向当前 SQLAlterTableSubpartitionAvailablePartitionNum，使其能回溯所属语法结构。 */
    public void setNumber(SQLIntegerExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.number = x;
    }

    /** 将当前 SQLAlterTableSubpartitionAvailablePartitionNum 交给 SQLASTVisitor。访问器要求继续时，依次访问数值，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, number);
        }
        visitor.endVisit(this);
    }

}
