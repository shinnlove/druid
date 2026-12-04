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

/** 通用 SQL 的 ALTER TABLE RENAME 语法节点，保存 to。 */
public class SQLAlterTableRename extends SQLObjectImpl implements SQLAlterTableItem {
    protected SQLExprTableSource to;

    public SQLAlterTableRename() {
    }

    public SQLAlterTableRename(SQLExpr to) {
        this.setTo(to);
    }

    /** 取得 to 对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTo() {
        return to;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public SQLName getToName() {
        if (to == null) {
            return null;
        }

        SQLExpr expr = to.expr;

        if (expr instanceof SQLName) {
            return (SQLName) expr;
        }

        return null;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLAlterTableRename，使其能回溯所属语法结构。 */
    public void setTo(SQLExprTableSource to) {
        if (to != null) {
            to.setParent(this);
        }
        this.to = to;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(to)。 */
    public void setTo(SQLExpr to) {
        this.setTo(new SQLExprTableSource(to));
    }

    /** 将当前 SQLAlterTableRename 交给 SQLASTVisitor。访问器要求继续时，依次访问 to，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, to);
        }
        visitor.endVisit(this);
    }

}
