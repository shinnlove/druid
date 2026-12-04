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
package com.alibaba.druid.sql.dialect.sqlserver.ast.stmt;

import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatement;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatementImpl;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;

/** sqlserver 方言的 SERVER SET TRANSACTION ISOLATION LEVEL 语句节点，保存 level。 */
public class SQLServerSetTransactionIsolationLevelStatement extends SQLServerStatementImpl implements SQLServerStatement {
    private String level;

    /** 将当前 SQLServerSetTransactionIsolationLevelStatement 交给 SQLServerASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 SQLServerSetTransactionIsolationLevelStatement 保存的 level 字符串。 */
    public String getLevel() {
        return level;
    }

    /** 将 level 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLevel(String level) {
        this.level = level;
    }
}
