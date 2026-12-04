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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 CREATE USER 语句节点，保存用户标识、口令、postgresqlWith 等。 */
public class SQLCreateUserStatement extends SQLStatementImpl implements SQLCreateStatement {
    private SQLName user;
    private SQLExpr password;
    private boolean postgresqlWith;
    private boolean postgresqlEncrypted;
    // oracle
    private SQLName defaultTableSpace;

    public SQLCreateUserStatement() {
    }

    /** 取得用户标识对应的 SQLName 子结构。 */
    public SQLName getUser() {
        return user;
    }

    /** 设置用户标识，并把传入子节点的父引用指向当前 SQLCreateUserStatement，使其能回溯所属语法结构。 */
    public void setUser(SQLName user) {
        if (user != null) {
            user.setParent(this);
        }
        this.user = user;
    }

    /** 读取 SQLCreateUserStatement 上保存的 postgresqlWith 标志。 */
    public boolean isPostgresqlWith() {
        return postgresqlWith;
    }

    /** 将 postgresqlWith 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPostgresqlWith(boolean postgresqlWith) {
        this.postgresqlWith = postgresqlWith;
    }

    /** 读取 SQLCreateUserStatement 上保存的 postgresqlEncrypted 标志。 */
    public boolean isPostgresqlEncrypted() {
        return postgresqlEncrypted;
    }

    /** 将 postgresqlEncrypted 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPostgresqlEncrypted(boolean postgresqlEncrypted) {
        this.postgresqlEncrypted = postgresqlEncrypted;
    }

    /** 取得口令对应的 SQLExpr 子结构。 */
    public SQLExpr getPassword() {
        return password;
    }

    /** 设置口令，并把传入子节点的父引用指向当前 SQLCreateUserStatement，使其能回溯所属语法结构。 */
    public void setPassword(SQLExpr password) {
        if (password != null) {
            password.setParent(this);
        }
        this.password = password;
    }

    /** 将当前 SQLCreateUserStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问用户标识、口令，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, user);
            acceptChild(visitor, password);
        }
        visitor.endVisit(this);
    }

    /** 返回 DDLObjectType.USER 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.USER;
    }
}
