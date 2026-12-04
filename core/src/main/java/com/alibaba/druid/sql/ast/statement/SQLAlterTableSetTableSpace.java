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

/** 通用 SQL 的 ALTER TABLE SET TABLE SPACE 语法节点，保存 tableSpaceName。 */
public class SQLAlterTableSetTableSpace extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLExpr tableSpaceName;

    /** 取得 tableSpaceName 对应的 SQLExpr 子结构。 */
    public SQLExpr getTableSpaceName() {
        return tableSpaceName;
    }

    /** 设置 tableSpaceName，并把传入子节点的父引用指向当前 SQLAlterTableSetTableSpace，使其能回溯所属语法结构。 */
    public void setTableSpaceName(SQLExpr tableSpaceName) {
        if (tableSpaceName != null) {
            tableSpaceName.setParent(this);
        }
        this.tableSpaceName = tableSpaceName;
    }

    /** 将当前 SQLAlterTableSetTableSpace 交给 SQLASTVisitor。访问器要求继续时，依次访问 tableSpaceName，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSpaceName);
        }
        visitor.endVisit(this);
    }

}
