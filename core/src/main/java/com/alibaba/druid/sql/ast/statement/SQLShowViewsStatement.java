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

/** 通用 SQL 的 SHOW VIEWS 语句节点，保存数据库名、LIKE 匹配条件。 */
public class SQLShowViewsStatement extends SQLStatementImpl implements SQLShowStatement, SQLReplaceable {
    protected SQLName database;
    protected SQLExpr like;

    /** 取得数据库名对应的 SQLName 子结构。 */
    public SQLName getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLShowViewsStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }

        this.database = x;
    }

    /** 取得 LIKE 匹配条件对应的 SQLExpr 子结构。 */
    public SQLExpr getLike() {
        return like;
    }

    /** 设置 LIKE 匹配条件，并把传入子节点的父引用指向当前 SQLShowViewsStatement，使其能回溯所属语法结构。 */
    public void setLike(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.like = x;
    }

    /** 将当前 SQLShowViewsStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问数据库名、LIKE 匹配条件。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, database);
            acceptChild(visitor, like);
        }
    }

    /** 按原子节点引用定位可替换项，可更新数据库名、LIKE 匹配条件。 */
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

        return false;
    }
}
