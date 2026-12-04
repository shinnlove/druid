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
package com.alibaba.druid.sql.dialect.presto.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** presto 方言的 ALTER SCHEMA 语句节点，保存模式名、newName。 */
public class PrestoAlterSchemaStatement extends SQLStatementImpl implements PrestoSQLStatement, SQLAlterStatement {
    private SQLName schemaName;

    private SQLIdentifierExpr newName;

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof PrestoASTVisitor) {
            this.accept0((PrestoASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 PrestoAlterSchemaStatement 交给 PrestoASTVisitor。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        visitor.visit(this);
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return schemaName;
    }

    /** 把传入的 SQLName 直接保存为模式名。 */
    public void setSchemaName(SQLName schemaName) {
        this.schemaName = schemaName;
    }

    /** 取得 newName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getNewName() {
        return newName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 newName。 */
    public void setNewName(SQLIdentifierExpr newName) {
        this.newName = newName;
    }
}
