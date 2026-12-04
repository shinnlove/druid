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
package com.alibaba.druid.sql.dialect.oscar.ast.stmt;

import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.oscar.visitor.OscarASTVisitor;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oscar 方言的 ALTER SCHEMA 语句节点，保存模式名、newName、newOwner。 */
public class OscarAlterSchemaStatement extends SQLStatementImpl implements OscarStatement, SQLAlterStatement {
    private SQLIdentifierExpr schemaName;
    private SQLIdentifierExpr newName;
    private SQLIdentifierExpr newOwner;

    /** 取得模式名对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getSchemaName() {
        return schemaName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为模式名。 */
    public void setSchemaName(SQLIdentifierExpr schemaName) {
        this.schemaName = schemaName;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        accept0((PGASTVisitor) visitor);
    }

    /** 取得 newName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getNewName() {
        return newName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 newName。 */
    public void setNewName(SQLIdentifierExpr newName) {
        this.newName = newName;
    }

    /** 取得 newOwner 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getNewOwner() {
        return newOwner;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 newOwner。 */
    public void setNewOwner(SQLIdentifierExpr newOwner) {
        this.newOwner = newOwner;
    }

    /** 将当前 OscarAlterSchemaStatement 交给 OscarASTVisitor。访问器要求继续时，依次访问模式名、newName、newOwner，最后回调 endVisit。 */
    @Override
    public void accept0(OscarASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.schemaName);
            acceptChild(visitor, this.newName);
            acceptChild(visitor, this.newOwner);
        }
        visitor.endVisit(this);
    }
}
