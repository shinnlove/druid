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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 BACKUP 语句节点，保存类型标记、action、properties。 */
public class SQLBackupStatement extends SQLStatementImpl {
    private SQLName type;
    private SQLName action;
    private List<SQLCharExpr> properties = new ArrayList<SQLCharExpr>();

    /** 将当前 SQLBackupStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问类型标记、action、properties，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.type);
            acceptChild(visitor, this.action);

            acceptChild(visitor, properties);
        }
        visitor.endVisit(this);
    }

    /** 取得类型标记对应的 SQLName 子结构。 */
    public SQLName getType() {
        return type;
    }

    /** 把传入的 SQLName 直接保存为类型标记。 */
    public void setType(SQLName type) {
        this.type = type;
    }

    /** 取得 action 对应的 SQLName 子结构。 */
    public SQLName getAction() {
        return action;
    }

    /** 把传入的 SQLName 直接保存为 action。 */
    public void setAction(SQLName action) {
        this.action = action;
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCharExpr> getProperties() {
        return properties;
    }
}
