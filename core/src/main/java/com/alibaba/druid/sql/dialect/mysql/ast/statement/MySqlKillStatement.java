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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** mysql 方言的 KILL 语句节点，保存类型标记、threadIds。 */
public class MySqlKillStatement extends SQLStatementImpl {
    private Type type;
    private List<SQLExpr> threadIds = new ArrayList<SQLExpr>();

    /** 列举 mysql 方言节点的 Type 取值，包括 CONNECTION、QUERY。 */
    public static enum Type {
        CONNECTION, QUERY
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public Type getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(Type type) {
        this.type = type;
    }

    /** 由 threadIds.get 完成返回值计算。 */
    public SQLExpr getThreadId() {
        return threadIds.get(0);
    }

    public void setThreadId(SQLExpr threadId) {
        if (this.threadIds.isEmpty()) {
            this.threadIds.add(threadId);
            return;
        }
        this.threadIds.set(0, threadId);
    }

    /** 返回对象持有的 threadIds 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getThreadIds() {
        return threadIds;
    }

    /** 将当前 MySqlKillStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 threadIds，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, threadIds);
        }
        visitor.endVisit(this);
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>emptyList();
    }
}
