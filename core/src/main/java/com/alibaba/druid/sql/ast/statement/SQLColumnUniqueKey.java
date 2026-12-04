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

import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COLUMN UNIQUE KEY 语法节点。 */
public class SQLColumnUniqueKey extends SQLConstraintImpl implements SQLColumnConstraint, SQLReplaceable {
    public SQLColumnUniqueKey() {
    }

    /** 将当前 SQLColumnUniqueKey 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
        }
        visitor.endVisit(this);
    }

    /** 新建 SQLColumnUniqueKey，交给 cloneTo 复制节点内容后返回。 */
    public SQLColumnUniqueKey clone() {
        SQLColumnUniqueKey x = new SQLColumnUniqueKey();
        super.cloneTo(x);
        return x;
    }
}
