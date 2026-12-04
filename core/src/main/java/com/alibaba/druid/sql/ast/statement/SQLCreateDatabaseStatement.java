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
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 通用 SQL 的 CREATE DATABASE 语句节点，保存名称节点、字符集、排序规则等。 */
public class SQLCreateDatabaseStatement extends SQLStatementImpl implements SQLCreateStatement {
    protected SQLName name;
    protected String characterSet;
    protected String collate;
    protected List<SQLCommentHint> hints;
    protected boolean ifNotExists;
    protected SQLExpr comment;
    protected SQLExpr location; // hive
    protected final List<SQLAssignItem> dbProperties = new ArrayList<SQLAssignItem>();
    protected Map<String, SQLExpr> options = new HashMap<String, SQLExpr>(); // for ads
    protected String user;

    protected SQLExpr password; // drds
    protected final List<SQLAssignItem> storedOn = new ArrayList<SQLAssignItem>(); // drds
    protected final List<List<SQLAssignItem>> storedBy = new ArrayList<List<SQLAssignItem>>(); // drds stored by
    protected SQLExpr storedAs;  // drds
    protected SQLExpr storedIn;  // drds

    //adb
    protected boolean physical;

    public SQLCreateDatabaseStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLCreateDatabaseStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLCreateDatabaseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        return children;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 读取字符集，结果来自当前对象的 characterSet 字段。 */
    public String getCharacterSet() {
        return characterSet;
    }

    /** 更新字符集，后续读取使用当前字段 characterSet。 */
    public void setCharacterSet(String characterSet) {
        this.characterSet = characterSet;
    }

    /** 读取排序规则，结果来自当前对象的 collate 字段。 */
    public String getCollate() {
        return collate;
    }

    /** 更新排序规则，后续读取使用当前字段 collate。 */
    public void setCollate(String collate) {
        this.collate = collate;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 读取用户标识，结果来自当前对象的 user 字段。 */
    public String getUser() {
        return user;
    }

    /** 更新用户标识，后续读取使用当前字段 user。 */
    public void setUser(String user) {
        this.user = user;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.comment = x;
    }

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 返回对象持有的 options 映射，调用方取得的是同一个容器引用。 */
    public Map<String, SQLExpr> getOptions() {
        return options;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /** 返回对象持有的 dbProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getDbProperties() {
        return dbProperties;
    }

    /** 更新选项集合，后续读取使用当前字段 options。 */
    public void setOptions(Map<String, SQLExpr> options) {
        this.options = options;
    }

    /** 返回对象持有的 storedOn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getStoredOn() {
        return storedOn;
    }

    /** 返回对象持有的 storedBy 集合，调用方取得的是同一个容器引用。 */
    public List<List<SQLAssignItem>> getStoredBy() {
        return storedBy;
    }

    /** 取得 storedAs 对应的 SQLExpr 子结构。 */
    public SQLExpr getStoredAs() {
        return storedAs;
    }

    /** 设置 storedAs，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public void setStoredAs(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedAs = x;
    }

    /** 取得 storedIn 对应的 SQLExpr 子结构。 */
    public SQLExpr getStoredIn() {
        return storedIn;
    }

    /** 设置 storedIn，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public void setStoredIn(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedIn = x;
    }

    /** 取得口令对应的 SQLExpr 子结构。 */
    public SQLExpr getPassword() {
        return password;
    }

    /** 设置口令，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public void setPassword(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.password = x;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public String getDatabaseName() {
        if (name == null) {
            return null;
        }

        if (name instanceof SQLName) {
            return ((SQLName) name).getSimpleName();
        }

        return null;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public void setDatabase(String database) {
        SQLExpr expr = SQLUtils.toSQLExpr(database);

        if (expr instanceof SQLIdentifierExpr && name instanceof SQLPropertyExpr) {
            ((SQLPropertyExpr) this.name).setName(database);
            return;
        }

        expr.setParent(this);
        this.name = (SQLName) expr;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr、SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public String getServer() {
        if (name instanceof SQLPropertyExpr) {
            SQLExpr owner = ((SQLPropertyExpr) name).getOwner();
            if (owner instanceof SQLIdentifierExpr) {
                return ((SQLIdentifierExpr) owner).getName();
            }

            if (owner instanceof SQLPropertyExpr) {
                return ((SQLPropertyExpr) owner).getName();
            }
        }

        return null;
    }

    /** 设置 server，并把传入子节点的父引用指向当前 SQLCreateDatabaseStatement，使其能回溯所属语法结构。 */
    public boolean setServer(String server) {
        if (name == null) {
            return false;
        }

        if (name instanceof SQLIdentifierExpr) {
            SQLPropertyExpr propertyExpr = new SQLPropertyExpr(new SQLIdentifierExpr(server), ((SQLIdentifierExpr) name).getName());
            propertyExpr.setParent(this);
            name = propertyExpr;
            return true;
        }

        if (name instanceof SQLPropertyExpr) {
            SQLPropertyExpr propertyExpr = (SQLPropertyExpr) name;
            SQLExpr owner = propertyExpr.getOwner();
            if (owner instanceof SQLIdentifierExpr) {
                propertyExpr.setOwner(new SQLIdentifierExpr(server));
                return true;
            } else if (owner instanceof SQLPropertyExpr) {
                ((SQLPropertyExpr) owner).setName(server);
                return true;
            }
        }

        return false;
    }

    /** 读取 SQLCreateDatabaseStatement 上保存的 physical 标志。 */
    public boolean isPhysical() {
        return physical;
    }

    /** 将 physical 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPhysical(boolean physical) {
        this.physical = physical;
    }

    /** 返回 DDLObjectType.DATABASE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.DATABASE;
    }
}
