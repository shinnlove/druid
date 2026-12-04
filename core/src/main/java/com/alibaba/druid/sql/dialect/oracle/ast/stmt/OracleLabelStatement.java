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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 LABEL 语句节点，保存 label。 */
public class OracleLabelStatement extends OracleStatementImpl {
    private SQLName label;

    public OracleLabelStatement() {
    }

    /** 初始化 OracleLabelStatement，保存 label。 */
    public OracleLabelStatement(SQLName label) {
        this.label = label;
    }

    /** 将当前 OracleLabelStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 label，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, label);
        }
        visitor.endVisit(this);
    }

    /** 取得 label 对应的 SQLName 子结构。 */
    public SQLName getLabel() {
        return label;
    }

    /** 把传入的 SQLName 直接保存为 label。 */
    public void setLabel(SQLName label) {
        this.label = label;
    }

}
