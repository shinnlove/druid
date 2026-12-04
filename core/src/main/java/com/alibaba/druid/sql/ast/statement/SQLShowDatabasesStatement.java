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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SHOW DATABASES 语句节点，保存 physical、full、数据库名等。 */
public class SQLShowDatabasesStatement extends SQLStatementImpl implements SQLShowStatement, SQLReplaceable {
    private boolean physical;
    private boolean full;

    private SQLName database;
    private SQLExpr like;
    private SQLExpr where;

    private boolean extra;

    public SQLShowDatabasesStatement() {
    }

    /** 读取 SQLShowDatabasesStatement 上保存的 physical 标志。 */
    public boolean isPhysical() {
        return physical;
    }

    /** 将 physical 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPhysical(boolean physical) {
        this.physical = physical;
    }

    /** 取得数据库名对应的 SQLName 子结构。 */
    public SQLName getDatabase() {
        return database;
    }

    /** 把传入的 SQLName 直接保存为数据库名。 */
    public void setDatabase(SQLName database) {
        this.database = database;
    }

    /** 取得 LIKE 匹配条件对应的 SQLExpr 子结构。 */
    public SQLExpr getLike() {
        return like;
    }

    /** 把传入的 SQLExpr 直接保存为 LIKE 匹配条件。 */
    public void setLike(SQLExpr like) {
        this.like = like;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 将当前 SQLShowDatabasesStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问数据库名、LIKE 匹配条件、WHERE 筛选条件，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
            acceptChild(visitor, like);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }

    /** 读取 SQLShowDatabasesStatement 上保存的 extra 标志。 */
    public boolean isExtra() {
        return extra;
    }

    /** 将 extra 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExtra(boolean extra) {
        this.extra = extra;
    }

    /** 读取 SQLShowDatabasesStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /** 按原子节点引用定位可替换项，可更新数据库名、LIKE 匹配条件、WHERE 筛选条件。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (database == expr) {
            setDatabase((SQLName) target);
            return true;
        }

        if (like == expr) {
            setLike(target);
            return true;
        }

        if (where == expr) {
            setWhere(target);
            return true;
        }

        return false;
    }
}
