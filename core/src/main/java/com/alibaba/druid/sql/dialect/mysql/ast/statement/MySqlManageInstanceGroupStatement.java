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
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 MANAGE INSTANCE GROUP 语句节点，保存 groupNames、replication、operation。 */
public class MySqlManageInstanceGroupStatement extends MySqlStatementImpl {
    private List<SQLExpr> groupNames = new ArrayList<SQLExpr>();
    private SQLIntegerExpr replication;
    private SQLName operation;

    /**
     * 将当前 MySqlManageInstanceGroupStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 groupNames、replication、operation，最后回调 endVisit。
     */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, groupNames);
            acceptChild(visitor, replication);
            acceptChild(visitor, operation);
        }
        visitor.endVisit(this);
    }

    public List<String> getGroupNamesToString() {
        List<String> names = new ArrayList<String>(groupNames.size());
        for (SQLExpr groupName : groupNames) {
            names.add(groupName.toString());
        }
        return names;
    }

    /** 返回对象持有的 groupNames 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getGroupNames() {
        return groupNames;
    }

    /** 取得 replication 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getReplication() {
        return replication;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 replication。 */
    public void setReplication(SQLIntegerExpr replication) {
        this.replication = replication;
    }

    /** 取得 operation 对应的 SQLName 子结构。 */
    public SQLName getOperation() {
        return operation;
    }

    /** 把传入的 SQLName 直接保存为 operation。 */
    public void setOperation(SQLName operation) {
        this.operation = operation;
    }
}
