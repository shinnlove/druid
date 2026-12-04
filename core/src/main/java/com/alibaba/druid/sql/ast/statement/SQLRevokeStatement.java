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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 REVOKE 语句节点，保存 grantOption。 */
public class SQLRevokeStatement extends SQLPrivilegeStatement {
    private boolean grantOption;

    public SQLRevokeStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLRevokeStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLRevokeStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 resource、users，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, resource);
            acceptChild(visitor, users);
        }
        visitor.endVisit(this);
    }

    /** 读取 SQLRevokeStatement 上保存的 grantOption 标志。 */
    public boolean isGrantOption() {
        return grantOption;
    }

    /** 将 grantOption 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setGrantOption(boolean grantOption) {
        this.grantOption = grantOption;
    }
}
