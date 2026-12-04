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
package com.alibaba.druid.sql.dialect.oracle.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.Arrays;
import java.util.List;

/** oracle 方言的 DATETIME 表达式节点，保存表达式、timeZone。 */
public class OracleDatetimeExpr extends OracleSQLObjectImpl implements SQLExpr {
    private SQLExpr expr;
    private SQLExpr timeZone;

    public OracleDatetimeExpr() {
    }

    /** 初始化 OracleDatetimeExpr，保存表达式、timeZone。 */
    public OracleDatetimeExpr(SQLExpr expr, SQLExpr timeZone) {
        this.expr = expr;
        this.timeZone = timeZone;
    }

    /** 将当前 OracleDatetimeExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问表达式、timeZone，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
            acceptChild(visitor, timeZone);
        }
        visitor.endVisit(this);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 把传入的 SQLExpr 直接保存为表达式。 */
    public void setExpr(SQLExpr expr) {
        this.expr = expr;
    }

    /** 取得 timeZone 对应的 SQLExpr 子结构。 */
    public SQLExpr getTimeZone() {
        return timeZone;
    }

    /** 把传入的 SQLExpr 直接保存为 timeZone。 */
    public void setTimeZone(SQLExpr timeZone) {
        this.timeZone = timeZone;
    }

    /** 构造 OracleDatetimeExpr 的副本，表达式、timeZone 使用各自的 clone 复制。 */
    public OracleDatetimeExpr clone() {
        OracleDatetimeExpr x = new OracleDatetimeExpr();

        if (expr != null) {
            x.setExpr(expr.clone());
        }

        if (timeZone != null) {
            x.setTimeZone(timeZone.clone());
        }

        return x;
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Arrays.<SQLObject>asList(this.expr, this.timeZone);
    }
}
