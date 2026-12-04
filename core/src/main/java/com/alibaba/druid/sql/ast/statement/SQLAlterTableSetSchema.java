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
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER TABLE SET SCHEMA 语法节点，保存模式名。 */
public class SQLAlterTableSetSchema extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLExpr schemaName;

    /** 取得模式名对应的 SQLExpr 子结构。 */
    public SQLExpr getSchemaName() {
        return schemaName;
    }

    /** 设置模式名，并把传入子节点的父引用指向当前 SQLAlterTableSetSchema，使其能回溯所属语法结构。 */
    public void setSchemaName(SQLExpr schemaName) {
        if (schemaName != null) {
            schemaName.setParent(this);
        }
        this.schemaName = schemaName;
    }

    /** 将当前 SQLAlterTableSetSchema 交给 SQLASTVisitor。访问器要求继续时，依次访问模式名，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, schemaName);
        }
        visitor.endVisit(this);
    }

}
