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
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW TABLE STATUS 语句节点，保存数据库名、表组、LIKE 匹配条件等。 */
public class MySqlShowTableStatusStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLName database;
    private SQLName tableGroup;
    private SQLExpr like;
    private SQLExpr where;

    public MySqlShowTableStatusStatement() {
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

    /** 将当前 MySqlShowTableStatusStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问数据库名、表组、LIKE 匹配条件、WHERE 筛选条件，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
            acceptChild(visitor, tableGroup);
            acceptChild(visitor, like);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }

    /** 取得表组对应的 SQLName 子结构。 */
    public SQLName getTableGroup() {
        return tableGroup;
    }

    /** 把传入的 SQLName 直接保存为表组。 */
    public void setTableGroup(SQLName tableGroup) {
        this.tableGroup = tableGroup;
    }
}
