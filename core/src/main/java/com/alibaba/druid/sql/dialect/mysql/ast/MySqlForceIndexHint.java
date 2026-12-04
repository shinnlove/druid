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
package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 FORCE INDEX HINT 语法节点。 */
public class MySqlForceIndexHint extends MySqlIndexHintImpl {
    public MySqlForceIndexHint() {
    }

    /** 将当前 MySqlForceIndexHint 交给 MySqlASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getIndexList());
        }
        visitor.endVisit(this);
    }

    /** 新建 MySqlForceIndexHint，交给 cloneTo 复制节点内容后返回。 */
    public MySqlForceIndexHint clone() {
        MySqlForceIndexHint x = new MySqlForceIndexHint();
        cloneTo(x);
        return x;
    }
}
