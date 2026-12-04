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
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW CREATE EVENT 语句节点，保存 eventName。 */
public class MySqlShowCreateEventStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLExpr eventName;

    /** 将当前 MySqlShowCreateEventStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 eventName，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, eventName);
        }
        visitor.endVisit(this);
    }

    /** 取得 eventName 对应的 SQLExpr 子结构。 */
    public SQLExpr getEventName() {
        return eventName;
    }

    /** 把传入的 SQLExpr 直接保存为 eventName。 */
    public void setEventName(SQLExpr eventName) {
        this.eventName = eventName;
    }

}
