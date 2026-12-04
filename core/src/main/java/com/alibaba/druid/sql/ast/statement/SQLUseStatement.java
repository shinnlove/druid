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
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 USE 语句节点，保存数据库名。 */
public class SQLUseStatement extends SQLStatementImpl implements SQLReplaceable {
    private SQLName database;

    public SQLUseStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLUseStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得数据库名对应的 SQLName 子结构。 */
    public SQLName getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLUseStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.database = x;
    }

    /** 将当前 SQLUseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问数据库名，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新数据库名。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.database == expr) {
            setDatabase((SQLName) target);
            return true;
        }

        return false;
    }

    /** 以子节点列表形式暴露数据库名，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(database);
    }
}
