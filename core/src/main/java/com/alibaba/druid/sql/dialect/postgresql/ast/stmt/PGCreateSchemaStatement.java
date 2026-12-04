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
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** postgresql 方言的 CREATE SCHEMA 语句节点，保存模式名、userName、IF NOT EXISTS 标志等。 */
public class PGCreateSchemaStatement extends SQLStatementImpl implements PGSQLStatement, SQLCreateStatement {
    private SQLName schemaName;
    private SQLIdentifierExpr userName;
    private boolean ifNotExists;
    private boolean authorization;
    private List<SQLCreateStatement> createStatements = new ArrayList<>();

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return schemaName;
    }

    /** 把传入的 SQLName 直接保存为模式名。 */
    public void setSchemaName(SQLName schemaName) {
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

    /** 读取 PGCreateSchemaStatement 上保存的 authorization 标志。 */
    public boolean isAuthorization() {
        return authorization;
    }

    /** 将 authorization 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAuthorization(boolean authorization) {
        this.authorization = authorization;
    }

    /** 返回对象持有的 createStatements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCreateStatement> getCreateStatements() {
        return createStatements;
    }

    /** 将 createStatements 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setCreateStatements(List<SQLCreateStatement> createStatements) {
        this.createStatements = createStatements;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGCreateSchemaStatement 交给 PGASTVisitor。访问器要求继续时，依次访问模式名、userName、stat，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.schemaName);
            acceptChild(visitor, this.userName);
        }

        if (this.createStatements != null && !this.createStatements.isEmpty()) {
            for (SQLCreateStatement stat : this.createStatements) {
                acceptChild(visitor, stat);
            }
        }

        visitor.endVisit(this);
    }
}
