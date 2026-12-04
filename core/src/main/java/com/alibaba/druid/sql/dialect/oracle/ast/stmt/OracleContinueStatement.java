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

/** oracle 方言的 CONTINUE 语句节点，保存 WHEN 条件、label。 */
public class OracleContinueStatement extends OracleStatementImpl {
    private SQLExpr when;
    private String label;

    /** 取得 WHEN 条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhen() {
        return when;
    }

    /** 设置 WHEN 条件，并把传入子节点的父引用指向当前 OracleContinueStatement，使其能回溯所属语法结构。 */
    public void setWhen(SQLExpr when) {
        if (when != null) {
            when.setParent(this);
        }
        this.when = when;
    }

    public String getLabel() {
        return label;
    }

    /** 将 label 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabel(String label) {
        this.label = label;
    }

    /** 将当前 OracleContinueStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 WHEN 条件，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, when);
        }
        visitor.endVisit(this);
    }

}
