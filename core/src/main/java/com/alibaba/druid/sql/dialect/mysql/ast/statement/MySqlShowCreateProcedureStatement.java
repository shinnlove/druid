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

/** mysql 方言的 SHOW CREATE PROCEDURE 语句节点，保存名称节点。 */
public class MySqlShowCreateProcedureStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLExpr name;

    /** 将当前 MySqlShowCreateProcedureStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 把传入的 SQLExpr 直接保存为名称节点。 */
    public void setName(SQLExpr functionName) {
        this.name = functionName;
    }

}
