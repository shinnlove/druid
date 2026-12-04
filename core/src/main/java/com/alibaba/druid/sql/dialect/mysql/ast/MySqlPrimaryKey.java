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
package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKey;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 PRIMARY KEY 语法节点。 */
public class MySqlPrimaryKey extends MySqlKey implements SQLPrimaryKey {
    public MySqlPrimaryKey() {
        dbType = DbType.mysql;
    }

    /** 将当前 MySqlPrimaryKey 交给 MySqlASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getColumns());
        }
        visitor.endVisit(this);
    }

    /** 新建 MySqlPrimaryKey，交给 cloneTo 复制节点内容后返回。 */
    public MySqlPrimaryKey clone() {
        MySqlPrimaryKey x = new MySqlPrimaryKey();
        cloneTo(x);
        return x;
    }
}
