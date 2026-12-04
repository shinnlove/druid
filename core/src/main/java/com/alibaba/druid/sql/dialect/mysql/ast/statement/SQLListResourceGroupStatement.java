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

import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** mysql 方言的 LIST RESOURCE GROUP 语句节点。 */
public class SQLListResourceGroupStatement
        extends SQLStatementImpl implements SQLCreateStatement {
    /** 将当前 SQLListResourceGroupStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }
}
