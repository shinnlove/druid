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
package com.alibaba.druid.sql.dialect.presto.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** presto 方言的 CREATE TABLE 语句节点。 */
public class PrestoCreateTableStatement extends SQLCreateTableStatement implements PrestoSQLStatement {
    public PrestoCreateTableStatement() {
        this.dbType = DbType.presto;
    }

    /** 初始化 PrestoCreateTableStatement，保存数据库方言。 */
    public PrestoCreateTableStatement(DbType dbType) {
        this.dbType = dbType;
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof PrestoASTVisitor) {
            this.accept0((PrestoASTVisitor) v);
        }
        super.accept0(v);
    }

    /** 将当前 PrestoCreateTableStatement 交给 PrestoASTVisitor。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        visitor.visit(this);
    }

    /** 沿用父类 acceptChild 的实现。 */
    protected void acceptChild(SQLASTVisitor v) {
        super.acceptChild(v);
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(PrestoCreateTableStatement x) {
        super.cloneTo(x);
    }

    /** 新建 PrestoCreateTableStatement，交给 cloneTo 复制节点内容后返回。 */
    public PrestoCreateTableStatement clone() {
        PrestoCreateTableStatement x = new PrestoCreateTableStatement();
        cloneTo(x);
        return x;
    }
}
