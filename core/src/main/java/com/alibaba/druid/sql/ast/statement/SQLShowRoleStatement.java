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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SHOW ROLE 语句节点，保存 grant。 */
public class SQLShowRoleStatement extends SQLStatementImpl implements SQLShowStatement {
    private SQLName grant;

    /** 将当前 SQLShowRoleStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 grant，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, grant);
        }
        visitor.endVisit(this);
    }

    /** 取得 grant 对应的 SQLName 子结构。 */
    public SQLName getGrant() {
        return grant;
    }

    /** 设置 grant，并把传入子节点的父引用指向当前 SQLShowRoleStatement，使其能回溯所属语法结构。 */
    public void setGrant(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.grant = x;
    }
}
