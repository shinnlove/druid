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
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oscar.visitor.OscarASTVisitor;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oscar 方言的 CREATE SCHEMA 语句节点，保存模式名、userName、IF NOT EXISTS 标志等。 */
public class OscarCreateSchemaStatement extends SQLStatementImpl implements OscarStatement, SQLCreateStatement {
    private SQLIdentifierExpr schemaName;
    private SQLIdentifierExpr userName;
    private boolean ifNotExists;
    private boolean authorization;

    /** 取得模式名对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getSchemaName() {
        return schemaName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为模式名。 */
    public void setSchemaName(SQLIdentifierExpr schemaName) {
        this.schemaName = schemaName;
    }

    /** 取得 userName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getUserName() {
        return userName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 userName。 */
    public void setUserName(SQLIdentifierExpr userName) {
        this.userName = userName;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 读取 OscarCreateSchemaStatement 上保存的 authorization 标志。 */
    public boolean isAuthorization() {
        return authorization;
    }

    /** 将 authorization 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAuthorization(boolean authorization) {
        this.authorization = authorization;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        accept0((PGASTVisitor) visitor);
    }

    /** 将当前 OscarCreateSchemaStatement 交给 OscarASTVisitor。访问器要求继续时，依次访问模式名、userName，最后回调 endVisit。 */
    @Override
    public void accept0(OscarASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.schemaName);
            acceptChild(visitor, this.userName);
        }
        visitor.endVisit(this);
    }
}
