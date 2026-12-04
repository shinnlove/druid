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
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW CREATE DATABASE 语句节点，保存数据库名、IF NOT EXISTS 标志。 */
public class MySqlShowCreateDatabaseStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLExpr database;

    private boolean ifNotExists;

    /** 将当前 MySqlShowCreateDatabaseStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问数据库名，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
        }
        visitor.endVisit(this);
    }

    /** 取得数据库名对应的 SQLExpr 子结构。 */
    public SQLExpr getDatabase() {
        return database;
    }

    /** 把传入的 SQLExpr 直接保存为数据库名。 */
    public void setDatabase(SQLExpr database) {
        this.database = database;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }
}
