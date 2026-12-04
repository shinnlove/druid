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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 CREATE SERVER 语句节点，保存名称节点、foreignDataWrapper、host 等。 */
public class MySqlCreateServerStatement extends MySqlStatementImpl implements SQLCreateStatement {
    private SQLName name;
    private SQLName foreignDataWrapper;
    private SQLExpr host;
    private SQLExpr database;
    private SQLExpr user;
    private SQLExpr password;
    private SQLExpr socket;
    private SQLExpr owner;
    private SQLExpr port;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 取得 foreignDataWrapper 对应的 SQLName 子结构。 */
    public SQLName getForeignDataWrapper() {
        return foreignDataWrapper;
    }

    /** 设置 foreignDataWrapper，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setForeignDataWrapper(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.foreignDataWrapper = x;
    }

    /** 取得 host 对应的 SQLExpr 子结构。 */
    public SQLExpr getHost() {
        return host;
    }

    /** 设置 host，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setHost(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.host = x;
    }

    /** 取得数据库名对应的 SQLExpr 子结构。 */
    public SQLExpr getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.database = x;
    }

    /** 取得用户标识对应的 SQLExpr 子结构。 */
    public SQLExpr getUser() {
        return user;
    }

    /** 设置用户标识，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setUser(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.user = x;
    }

    /** 取得口令对应的 SQLExpr 子结构。 */
    public SQLExpr getPassword() {
        return password;
    }

    /** 设置口令，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setPassword(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.password = x;
    }

    /** 取得 socket 对应的 SQLExpr 子结构。 */
    public SQLExpr getSocket() {
        return socket;
    }

    /** 设置 socket，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setSocket(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.socket = x;
    }

    /** 取得限定名的所属对象对应的 SQLExpr 子结构。 */
    public SQLExpr getOwner() {
        return owner;
    }

    /** 设置限定名的所属对象，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setOwner(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.owner = x;
    }

    /** 取得 port 对应的 SQLExpr 子结构。 */
    public SQLExpr getPort() {
        return port;
    }

    /** 设置 port，并把传入子节点的父引用指向当前 MySqlCreateServerStatement，使其能回溯所属语法结构。 */
    public void setPort(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.port = x;
    }

    /**
     * 将当前 MySqlCreateServerStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、foreignDataWrapper、host、数据库名等，最后回调 endVisit。
     */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, foreignDataWrapper);
            acceptChild(visitor, host);
            acceptChild(visitor, database);
            acceptChild(visitor, user);
            acceptChild(visitor, password);
            acceptChild(visitor, socket);
            acceptChild(visitor, owner);
            acceptChild(visitor, port);
        }
        visitor.endVisit(this);
    }
}
