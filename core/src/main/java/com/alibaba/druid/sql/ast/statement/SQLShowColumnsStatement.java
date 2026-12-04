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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SHOW COLUMNS 语句节点，保存 full、表节点、数据库名等。 */
public class SQLShowColumnsStatement extends SQLStatementImpl implements SQLShowStatement, SQLReplaceable {
    private boolean full;

    private SQLName table;
    private SQLName database;
    private SQLExpr like;
    private SQLExpr where;

    /** 读取 SQLShowColumnsStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /** 取得表节点对应的 SQLName 子结构。 */
    public SQLName getTable() {
        return table;
    }

    /** 按 SQLPropertyExpr 等对象类型分派，相关处理可继续读 setDatabase。 */
    public void setTable(SQLName table) {
        if (table instanceof SQLPropertyExpr) {
            SQLPropertyExpr propExpr = (SQLPropertyExpr) table;
            this.setDatabase((SQLName) propExpr.getOwner());
            this.table = new SQLIdentifierExpr(propExpr.getName());
            return;
        }
        this.table = table;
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

    /** 将当前 SQLShowColumnsStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、数据库名、LIKE 匹配条件、WHERE 筛选条件，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, table);
            acceptChild(visitor, database);
            acceptChild(visitor, like);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表节点、数据库名、LIKE 匹配条件、WHERE 筛选条件，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (table != null) {
            children.add(table);
        }
        if (database != null) {
            children.add(database);
        }
        if (like != null) {
            children.add(like);
        }
        if (where != null) {
            children.add(where);
        }
        return children;
    }

    /** 按原子节点引用定位可替换项，可更新表节点、数据库名、LIKE 匹配条件等。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (table == expr) {
            setTable((SQLName) target);
            return true;
        }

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
