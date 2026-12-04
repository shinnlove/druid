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

/** mysql 方言的 SHOW BIN LOG EVENTS 语句节点，保存 in、FROM 子句中的数据来源、LIMIT 结果集范围。 */
public class MySqlShowBinLogEventsStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLExpr in;
    private SQLExpr from;
    private SQLLimit limit;

    /** 将当前 MySqlShowBinLogEventsStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 in、FROM 子句中的数据来源、LIMIT 结果集范围，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, in);
            acceptChild(visitor, from);
            acceptChild(visitor, limit);
        }
        visitor.endVisit(this);
    }

    /** 取得 in 对应的 SQLExpr 子结构。 */
    public SQLExpr getIn() {
        return in;
    }

    /** 把传入的 SQLExpr 直接保存为 in。 */
    public void setIn(SQLExpr in) {
        this.in = in;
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

    /** 设置 LIMIT 结果集范围，并把传入子节点的父引用指向当前 MySqlShowBinLogEventsStatement，使其能回溯所属语法结构。 */
    public void setLimit(SQLLimit limit) {
        if (limit != null) {
            limit.setParent(this);
        }
        this.limit = limit;
    }

}
