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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 DROP USER 语句节点，保存 users、IF EXISTS 标志、级联标志。 */
public class SQLDropUserStatement extends SQLStatementImpl implements SQLDropStatement, SQLReplaceable {
    private List<SQLExpr> users = new ArrayList<SQLExpr>(2);

    protected boolean ifExists;

    protected boolean cascade;

    public SQLDropUserStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropUserStatement(DbType dbType) {
        super(dbType);
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 返回对象持有的 users 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getUsers() {
        return users;
    }

    /** 追加用户标识，并把传入子节点的父引用指向当前 SQLDropUserStatement，使其能回溯所属语法结构。 */
    public void addUser(SQLExpr user) {
        if (user != null) {
            user.setParent(this);
        }
        this.users.add(user);
    }

    /** 将当前 SQLDropUserStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 users，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, users);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 users 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return users;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i) == expr) {
                target.setParent(this);
                users.set(i, target);
                return true;
            }
        }

        return false;
    }

    /** 返回 DDLObjectType.USER 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.USER;
    }
}
