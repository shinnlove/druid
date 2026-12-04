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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 FLASHBACK 语句节点，保存名称节点、renameTo。 */
public class MySqlFlashbackStatement extends MySqlStatementImpl {
    private SQLName name;
    private SQLName renameTo;

    /** 将当前 MySqlFlashbackStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、renameTo，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, renameTo);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MySqlFlashbackStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 取得 renameTo 对应的 SQLName 子结构。 */
    public SQLName getRenameTo() {
        return renameTo;
    }

    /** 设置 renameTo，并把传入子节点的父引用指向当前 MySqlFlashbackStatement，使其能回溯所属语法结构。 */
    public void setRenameTo(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.renameTo = x;
    }
}
