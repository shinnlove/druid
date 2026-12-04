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
import java.util.List;

/** 通用 SQL 的 DROP DATABASE 语句节点，保存数据库名、IF EXISTS 标志、restrict 等。 */
public class SQLDropDatabaseStatement extends SQLStatementImpl implements SQLDropStatement, SQLReplaceable {
    private SQLExpr database;
    private boolean ifExists;
    private Boolean restrict;
    private boolean cascade;

    //adb
    private boolean physical;

    public SQLDropDatabaseStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropDatabaseStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLDropDatabaseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问数据库名，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
        }
        visitor.endVisit(this);
    }

    public SQLName getName() {
        return (SQLName) database;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public String getDatabaseName() {
        if (database == null) {
            return null;
        }

        if (database instanceof SQLName) {
            return ((SQLName) database).getSimpleName();
        }

        return null;
    }

    /** 取得数据库名对应的 SQLExpr 子结构。 */
    public SQLExpr getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLDropDatabaseStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLExpr database) {
        if (database != null) {
            database.setParent(this);
        }
        this.database = database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLDropDatabaseStatement，使其能回溯所属语法结构。 */
    public void setDatabase(String database) {
        SQLExpr expr = SQLUtils.toSQLExpr(database);

        if (expr instanceof SQLIdentifierExpr && this.database instanceof SQLPropertyExpr) {
            ((SQLPropertyExpr) this.database).setName(database);
            return;
        }

        expr.setParent(this);
        this.database = expr;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr、SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public String getServer() {
        if (database instanceof SQLPropertyExpr) {
            SQLExpr owner = ((SQLPropertyExpr) database).getOwner();
            if (owner instanceof SQLIdentifierExpr) {
                return ((SQLIdentifierExpr) owner).getName();
            }

            if (owner instanceof SQLPropertyExpr) {
                return ((SQLPropertyExpr) owner).getName();
            }
        }

        return null;
    }

    /** 设置 server，并把传入子节点的父引用指向当前 SQLDropDatabaseStatement，使其能回溯所属语法结构。 */
    public boolean setServer(String server) {
        if (database == null) {
            return false;
        }

        if (database instanceof SQLIdentifierExpr) {
            SQLPropertyExpr propertyExpr = new SQLPropertyExpr(new SQLIdentifierExpr(server), ((SQLIdentifierExpr) database).getName());
            propertyExpr.setParent(this);
            database = propertyExpr;
            return true;
        }

        if (database instanceof SQLPropertyExpr) {
            SQLPropertyExpr propertyExpr = (SQLPropertyExpr) database;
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

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 以子节点列表形式暴露数据库名，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (database != null) {
            children.add(database);
        }
        return children;
    }

    /** 按原子节点引用定位可替换项，可更新数据库名。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (database == expr) {
            setDatabase(target);
            return true;
        }

        return false;
    }

    /** 读取 SQLDropDatabaseStatement 上保存的 restrict 标志。 */
    public Boolean getRestrict() {
        return restrict;
    }

    public boolean isRestrict() {
        if (restrict == null) {
            return !cascade;
        }
        return restrict;
    }

    /** 将 restrict 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 读取 SQLDropDatabaseStatement 上保存的 physical 标志。 */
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
