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

/** mysql 方言的 BINLOG 语句节点，保存表达式。 */
public class MySqlBinlogStatement extends MySqlStatementImpl {
    private SQLExpr expr;

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 把传入的 SQLExpr 直接保存为表达式。 */
    public void setExpr(SQLExpr expr) {
        this.expr = expr;
    }

    /** 将当前 MySqlBinlogStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
        }
        visitor.endVisit(this);
    }
}
