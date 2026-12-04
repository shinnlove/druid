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
package com.alibaba.druid.sql.dialect.db2.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.db2.ast.DB2Statement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2ASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** db2 方言的 CREATE SCHEMA 语句节点，保存模式名、createStatements。 */
public class DB2CreateSchemaStatement extends SQLStatementImpl implements DB2Statement, SQLCreateStatement {
    private SQLName schemaName;
    private List<SQLCreateStatement> createStatements = new ArrayList<>();

    /** 由 this.getSchemaName 完成返回值计算。 */
    public SQLName getName() {
        return this.getSchemaName();
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return schemaName;
    }

    /** 把传入的 SQLName 直接保存为模式名。 */
    public void setSchemaName(SQLName schemaName) {
        this.schemaName = schemaName;
    }

    /** 返回对象持有的 createStatements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCreateStatement> getCreateStatements() {
        return createStatements;
    }

    /** 将 createStatements 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setCreateStatements(List<SQLCreateStatement> createStatements) {
        this.createStatements = createStatements;
    }

    /** 将通用访问器分派到 DB2ASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof DB2ASTVisitor) {
            accept0((DB2ASTVisitor) visitor);
        }
    }

    /** 将当前 DB2CreateSchemaStatement 交给 DB2ASTVisitor。访问器要求继续时，依次访问模式名、stat，最后回调 endVisit。 */
    @Override
    public void accept0(DB2ASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.schemaName);
        }

        if (this.createStatements != null && !this.createStatements.isEmpty()) {
            for (SQLCreateStatement stat : this.createStatements) {
                acceptChild(visitor, stat);
            }
        }

        visitor.endVisit(this);
    }
}
