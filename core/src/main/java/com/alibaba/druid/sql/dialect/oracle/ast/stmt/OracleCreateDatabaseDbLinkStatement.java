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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 CREATE DATABASE DB LINK 语句节点，保存 shared、isPublic、名称节点等。 */
public class OracleCreateDatabaseDbLinkStatement extends OracleStatementImpl implements SQLCreateStatement {
    private boolean shared;
    private boolean isPublic;

    private SQLName name;

    private SQLName user;

    private String password;

    private SQLExpr using;

    private SQLExpr authenticatedUser;
    private String authenticatedPassword;

    /** 读取 OracleCreateDatabaseDbLinkStatement 上保存的 shared 标志。 */
    public boolean isShared() {
        return shared;
    }

    /** 将 shared 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setShared(boolean shared) {
        this.shared = shared;
    }

    /** 读取 OracleCreateDatabaseDbLinkStatement 上保存的 isPublic 标志。 */
    public boolean isPublic() {
        return isPublic;
    }

    /** 将 isPublic 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPublic(boolean value) {
        this.isPublic = value;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 取得用户标识对应的 SQLName 子结构。 */
    public SQLName getUser() {
        return user;
    }

    /** 把传入的 SQLName 直接保存为用户标识。 */
    public void setUser(SQLName user) {
        this.user = user;
    }

    /** 读取口令，结果来自当前对象的 password 字段。 */
    public String getPassword() {
        return password;
    }

    /** 更新口令，后续读取使用当前字段 password。 */
    public void setPassword(String password) {
        this.password = password;
    }

    /** 取得 USING 子句对应的 SQLExpr 子结构。 */
    public SQLExpr getUsing() {
        return using;
    }

    /** 把传入的 SQLExpr 直接保存为 USING 子句。 */
    public void setUsing(SQLExpr using) {
        this.using = using;
    }

    /** 取得 authenticatedUser 对应的 SQLExpr 子结构。 */
    public SQLExpr getAuthenticatedUser() {
        return authenticatedUser;
    }

    /** 把传入的 SQLExpr 直接保存为 authenticatedUser。 */
    public void setAuthenticatedUser(SQLExpr authenticatedUser) {
        this.authenticatedUser = authenticatedUser;
    }

    public String getAuthenticatedPassword() {
        return authenticatedPassword;
    }

    /** 将 authenticatedPassword 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setAuthenticatedPassword(String authenticatedPassword) {
        this.authenticatedPassword = authenticatedPassword;
    }

    /**
     * 将当前 OracleCreateDatabaseDbLinkStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点、用户标识、USING 子句、authenticatedUser，最后回调 endVisit。
     */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, user);
            acceptChild(visitor, using);
            acceptChild(visitor, authenticatedUser);
        }
        visitor.endVisit(this);
    }
}
