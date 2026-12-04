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
package com.alibaba.druid.sql.dialect.sqlserver.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatement;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatementImpl;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;

/** sqlserver 方言的 SERVER WAIT FOR 语句节点，保存 delay、time、语句对象等。 */
public class SQLServerWaitForStatement extends SQLServerStatementImpl implements SQLServerStatement {
    private SQLExpr delay;

    private SQLExpr time;

    private SQLStatement statement;

    private SQLExpr timeout;

    /** 将当前 SQLServerWaitForStatement 交给 SQLServerASTVisitor。访问器要求继续时，依次访问 delay、time、语句对象、timeout，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, delay);
            acceptChild(visitor, time);
            acceptChild(visitor, statement);
            acceptChild(visitor, timeout);
        }
        visitor.endVisit(this);
    }

    /** 取得 delay 对应的 SQLExpr 子结构。 */
    public SQLExpr getDelay() {
        return delay;
    }

    /** 把传入的 SQLExpr 直接保存为 delay。 */
    public void setDelay(SQLExpr delay) {
        this.delay = delay;
    }

    /** 取得 time 对应的 SQLExpr 子结构。 */
    public SQLExpr getTime() {
        return time;
    }

    /** 把传入的 SQLExpr 直接保存为 time。 */
    public void setTime(SQLExpr time) {
        this.time = time;
    }

    /** 取得语句对象对应的 SQLStatement 子结构。 */
    public SQLStatement getStatement() {
        return statement;
    }

    /** 把传入的 SQLStatement 直接保存为语句对象。 */
    public void setStatement(SQLStatement statement) {
        this.statement = statement;
    }

    /** 取得 timeout 对应的 SQLExpr 子结构。 */
    public SQLExpr getTimeout() {
        return timeout;
    }

    /** 把传入的 SQLExpr 直接保存为 timeout。 */
    public void setTimeout(SQLExpr timeout) {
        this.timeout = timeout;
    }
}
