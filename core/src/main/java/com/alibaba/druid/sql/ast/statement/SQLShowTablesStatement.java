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

/** 通用 SQL 的 SHOW TABLES 语句节点，保存 extended、数据库名、LIKE 匹配条件等。 */
public class SQLShowTablesStatement extends SQLStatementImpl implements SQLShowStatement, SQLReplaceable {
    private boolean extended;
    protected SQLName database;
    protected SQLExpr like;

    // for mysql
    protected boolean full;
    protected SQLExpr where;

    /** 取得数据库名对应的 SQLName 子结构。 */
    public SQLName getDatabase() {
        return database;
    }

    /** 取得数据库名对应的 SQLName 子结构。 */
    public SQLName getFrom() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLShowTablesStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLName database) {
        if (database != null) {
            database.setParent(this);
        }

        this.database = database;
    }

    /** 取得 LIKE 匹配条件对应的 SQLExpr 子结构。 */
    public SQLExpr getLike() {
        return like;
    }

    /** 设置 LIKE 匹配条件，并把传入子节点的父引用指向当前 SQLShowTablesStatement，使其能回溯所属语法结构。 */
    public void setLike(SQLExpr like) {
        if (like != null) {
            like.setParent(this);
        }

        this.like = like;
    }

    /** 读取 SQLShowTablesStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 将当前 SQLShowTablesStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问数据库名、LIKE 匹配条件，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
            acceptChild(visitor, like);
        }
        visitor.endVisit(this);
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

    /** 读取 SQLShowTablesStatement 上保存的 extended 标志。 */
    public boolean isExtended() {
        return extended;
    }

    /** 将 extended 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExtended(boolean extended) {
        this.extended = extended;
    }
}
