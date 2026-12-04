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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 RAISE 语句节点，保存 exception。 */
public class OracleRaiseStatement extends OracleStatementImpl {
    private SQLExpr exception;

    /** 取得 exception 对应的 SQLExpr 子结构。 */
    public SQLExpr getException() {
        return exception;
    }

    /** 把传入的 SQLExpr 直接保存为 exception。 */
    public void setException(SQLExpr exception) {
        this.exception = exception;
    }

    /** 将当前 OracleRaiseStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 exception，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, exception);
        }
        visitor.endVisit(this);
    }

}
