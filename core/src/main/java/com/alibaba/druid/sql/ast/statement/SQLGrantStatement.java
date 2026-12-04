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
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 GRANT 语句节点，保存 maxQueriesPerHour、maxUpdatesPerHour、maxConnectionsPerHour 等。 */
public class SQLGrantStatement extends SQLPrivilegeStatement {
    // mysql
    private SQLExpr maxQueriesPerHour;
    private SQLExpr maxUpdatesPerHour;
    private SQLExpr maxConnectionsPerHour;
    private SQLExpr maxUserConnections;

    private boolean adminOption;

    private SQLExpr identifiedBy;
    private String identifiedByPassword;

    private boolean withGrantOption;

    public SQLGrantStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLGrantStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLGrantStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 privileges、resource、users、identifiedBy，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.privileges);
            acceptChild(visitor, resource);
            acceptChild(visitor, users);
            acceptChild(visitor, identifiedBy);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 privileges、resource、users、identifiedBy，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        children.addAll(privileges);
        if (resource != null) {
            children.add(resource);
        }
        if (users != null) {
            children.addAll(users);
        }
        if (identifiedBy != null) {
            children.add(identifiedBy);
        }
        return children;
    }

    /** 取得 resourceType 对应的 SQLObjectType 子结构。 */
    public SQLObjectType getResourceType() {
        return resourceType;
    }

    /** 把传入的 SQLObjectType 直接保存为 resourceType。 */
    public void setResourceType(SQLObjectType resourceType) {
        this.resourceType = resourceType;
    }

    /** 取得 maxQueriesPerHour 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxQueriesPerHour() {
        return maxQueriesPerHour;
    }

    /** 把传入的 SQLExpr 直接保存为 maxQueriesPerHour。 */
    public void setMaxQueriesPerHour(SQLExpr maxQueriesPerHour) {
        this.maxQueriesPerHour = maxQueriesPerHour;
    }

    /** 取得 maxUpdatesPerHour 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxUpdatesPerHour() {
        return maxUpdatesPerHour;
    }

    /** 把传入的 SQLExpr 直接保存为 maxUpdatesPerHour。 */
    public void setMaxUpdatesPerHour(SQLExpr maxUpdatesPerHour) {
        this.maxUpdatesPerHour = maxUpdatesPerHour;
    }

    /** 取得 maxConnectionsPerHour 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxConnectionsPerHour() {
        return maxConnectionsPerHour;
    }

    /** 把传入的 SQLExpr 直接保存为 maxConnectionsPerHour。 */
    public void setMaxConnectionsPerHour(SQLExpr maxConnectionsPerHour) {
        this.maxConnectionsPerHour = maxConnectionsPerHour;
    }

    /** 取得 maxUserConnections 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxUserConnections() {
        return maxUserConnections;
    }

    /** 把传入的 SQLExpr 直接保存为 maxUserConnections。 */
    public void setMaxUserConnections(SQLExpr maxUserConnections) {
        this.maxUserConnections = maxUserConnections;
    }

    /** 读取 SQLGrantStatement 上保存的 adminOption 标志。 */
    public boolean isAdminOption() {
        return adminOption;
    }

    /** 将 adminOption 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAdminOption(boolean adminOption) {
        this.adminOption = adminOption;
    }

    /** 取得 identifiedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getIdentifiedBy() {
        return identifiedBy;
    }

    /** 把传入的 SQLExpr 直接保存为 identifiedBy。 */
    public void setIdentifiedBy(SQLExpr identifiedBy) {
        this.identifiedBy = identifiedBy;
    }

    /** 读取 SQLGrantStatement 保存的 identifiedByPassword 字符串。 */
    public String getIdentifiedByPassword() {
        return identifiedByPassword;
    }

    /** 将 identifiedByPassword 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setIdentifiedByPassword(String identifiedByPassword) {
        this.identifiedByPassword = identifiedByPassword;
    }

    /** 读取 SQLGrantStatement 上保存的 withGrantOption 标志。 */
    public boolean getWithGrantOption() {
        return withGrantOption;
    }

    /** 将 withGrantOption 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithGrantOption(boolean withGrantOption) {
        this.withGrantOption = withGrantOption;
    }
}
