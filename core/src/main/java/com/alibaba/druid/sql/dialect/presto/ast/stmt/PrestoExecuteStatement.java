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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** presto 方言的 EXECUTE 语句节点，保存 statementName、参数列表。 */
public class PrestoExecuteStatement extends SQLStatementImpl implements PrestoSQLStatement {
    private SQLName statementName;
    private final List<SQLExpr> parameters = new ArrayList<SQLExpr>();

    public PrestoExecuteStatement() {
        dbType = DbType.presto;
    }

    /** 取得 statementName 对应的 SQLName 子结构。 */
    public SQLName getStatementName() {
        return statementName;
    }

    /** 把传入的 SQLName 直接保存为 statementName。 */
    public void setStatementName(SQLName statementName) {
        this.statementName = statementName;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getParameters() {
        return parameters;
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof PrestoASTVisitor) {
            this.accept0((PrestoASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 PrestoExecuteStatement 交给 PrestoASTVisitor。访问器要求继续时，依次访问 statementName、参数列表，最后回调 endVisit。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, statementName);
            acceptChild(visitor, parameters);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 statementName、参数列表，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (statementName != null) {
            children.add(statementName);
        }
        children.addAll(this.parameters);
        return children;
    }
}
