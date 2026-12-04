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

/** 通用 SQL 的 ALTER VIEW RENAME 语句节点，保存名称节点、to、changeOwnerTo。 */
public class SQLAlterViewRenameStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLName name;
    private SQLName to;

    private SQLName changeOwnerTo;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLAlterViewRenameStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLAlterViewRenameStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.to = x;
    }

    /** 取得 changeOwnerTo 对应的 SQLName 子结构。 */
    public SQLName getChangeOwnerTo() {
        return changeOwnerTo;
    }

    /** 设置 changeOwnerTo，并把传入子节点的父引用指向当前 SQLAlterViewRenameStatement，使其能回溯所属语法结构。 */
    public void setChangeOwnerTo(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.changeOwnerTo = x;
    }

    /** 将当前 SQLAlterViewRenameStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、to、changeOwnerTo，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, to);
            acceptChild(visitor, changeOwnerTo);
        }
        visitor.endVisit(this);
    }
}
