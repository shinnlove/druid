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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PRIVILEGE 语句节点，保存 privileges、users、resource 等。 */
public abstract class SQLPrivilegeStatement extends SQLStatementImpl {
    protected final List<SQLPrivilegeItem> privileges = new ArrayList<SQLPrivilegeItem>();
    protected List<SQLExpr> users = new ArrayList<SQLExpr>();
    protected SQLObject resource;

    // mysql
    protected SQLObjectType resourceType;

    public SQLPrivilegeStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLPrivilegeStatement(DbType dbType) {
        super(dbType);
    }

    /** 返回对象持有的 users 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getUsers() {
        return users;
    }

    /** 追加用户标识，并把传入子节点的父引用指向当前 SQLPrivilegeStatement，使其能回溯所属语法结构。 */
    public void addUser(SQLExpr user) {
        if (user == null) {
            return;
        }
        user.setParent(this);
        this.users.add(user);
    }

    /** 将 users 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setUsers(List<SQLExpr> users) {
        this.users = users;
    }

    /** 取得 resource 对应的 SQLObject 子结构。 */
    public SQLObject getResource() {
        return resource;
    }

    /** 设置 resource，并把传入子节点的父引用指向当前 SQLPrivilegeStatement，使其能回溯所属语法结构。 */
    public void setResource(SQLObject x) {
        if (x != null) {
            x.setParent(this);
        }

        this.resource = x;
    }

    /** 设置 resource，并把传入子节点的父引用指向当前 SQLPrivilegeStatement，使其能回溯所属语法结构。 */
    public void setResource(SQLExpr resource) {
        if (resource != null) {
            resource.setParent(this);
        }
        this.resource = resource;
    }

    /** 返回对象持有的 privileges 集合，调用方取得的是同一个容器引用。 */
    public List<SQLPrivilegeItem> getPrivileges() {
        return privileges;
    }

    /** 取得 resourceType 对应的 SQLObjectType 子结构。 */
    public SQLObjectType getResourceType() {
        return resourceType;
    }

    /** 把传入的 SQLObjectType 直接保存为 resourceType。 */
    public void setResourceType(SQLObjectType x) {
        this.resourceType = x;
    }

}
