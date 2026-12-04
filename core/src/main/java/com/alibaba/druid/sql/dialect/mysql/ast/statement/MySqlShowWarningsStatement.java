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

import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW WARNINGS 语句节点，保存 count、LIMIT 结果集范围。 */
public class MySqlShowWarningsStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private boolean count;
    private SQLLimit limit;

    /** 读取 MySqlShowWarningsStatement 上保存的 count 标志。 */
    public boolean isCount() {
        return count;
    }

    /** 将 count 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCount(boolean count) {
        this.count = count;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 把传入的 SQLLimit 直接保存为 LIMIT 结果集范围。 */
    public void setLimit(SQLLimit limit) {
        this.limit = limit;
    }

    /** 将当前 MySqlShowWarningsStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 LIMIT 结果集范围，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, limit);
        }
        visitor.endVisit(this);
    }
}
