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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ERROR LOGGING 语法节点，保存 INTO 目标、simpleExpression、LIMIT 结果集范围。 */
public class SQLErrorLoggingClause extends SQLObjectImpl {
    private SQLName into;
    private SQLExpr simpleExpression;
    private SQLExpr limit;

    /** 将当前 SQLErrorLoggingClause 交给 SQLASTVisitor。访问器要求继续时，依次访问 INTO 目标、simpleExpression、LIMIT 结果集范围，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, into);
            acceptChild(visitor, simpleExpression);
            acceptChild(visitor, limit);
        }
        visitor.endVisit(this);
    }

    /** 取得 INTO 目标对应的 SQLName 子结构。 */
    public SQLName getInto() {
        return into;
    }

    /** 把传入的 SQLName 直接保存为 INTO 目标。 */
    public void setInto(SQLName into) {
        this.into = into;
    }

    /** 取得 simpleExpression 对应的 SQLExpr 子结构。 */
    public SQLExpr getSimpleExpression() {
        return simpleExpression;
    }

    /** 把传入的 SQLExpr 直接保存为 simpleExpression。 */
    public void setSimpleExpression(SQLExpr simpleExpression) {
        this.simpleExpression = simpleExpression;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLExpr 子结构。 */
    public SQLExpr getLimit() {
        return limit;
    }

    /** 把传入的 SQLExpr 直接保存为 LIMIT 结果集范围。 */
    public void setLimit(SQLExpr limit) {
        this.limit = limit;
    }

    /** 构造 SQLErrorLoggingClause 的副本，INTO 目标、simpleExpression、LIMIT 结果集范围使用各自的 clone 复制。 */
    public SQLErrorLoggingClause clone() {
        SQLErrorLoggingClause x = new SQLErrorLoggingClause();
        if (into != null) {
            x.setInto(into.clone());
        }
        if (simpleExpression != null) {
            x.setSimpleExpression(simpleExpression.clone());
        }
        if (limit != null) {
            x.setLimit(limit.clone());
        }
        return x;
    }

}
