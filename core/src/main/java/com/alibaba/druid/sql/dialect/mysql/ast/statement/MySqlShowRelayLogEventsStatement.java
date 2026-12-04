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
import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW RELAY LOG EVENTS 语句节点，保存 logName、FROM 子句中的数据来源、LIMIT 结果集范围。 */
public class MySqlShowRelayLogEventsStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLExpr logName;
    private SQLExpr from;
    private SQLLimit limit;

    /** 取得 logName 对应的 SQLExpr 子结构。 */
    public SQLExpr getLogName() {
        return logName;
    }

    /** 把传入的 SQLExpr 直接保存为 logName。 */
    public void setLogName(SQLExpr logName) {
        this.logName = logName;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLExpr 子结构。 */
    public SQLExpr getFrom() {
        return from;
    }

    /** 把传入的 SQLExpr 直接保存为 FROM 子句中的数据来源。 */
    public void setFrom(SQLExpr from) {
        this.from = from;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 把传入的 SQLLimit 直接保存为 LIMIT 结果集范围。 */
    public void setLimit(SQLLimit limit) {
        this.limit = limit;
    }

    /**
     * 将当前 MySqlShowRelayLogEventsStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 logName、FROM 子句中的数据来源、LIMIT 结果集范围，最后回调 endVisit。
     */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, logName);
            acceptChild(visitor, from);
            acceptChild(visitor, limit);
        }
        visitor.endVisit(this);
    }
}
