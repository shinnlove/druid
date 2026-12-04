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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW JOB STATUS 语句节点，保存 sync、WHERE 筛选条件。 */
public class MySqlShowJobStatusStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private boolean sync;
    private SQLExpr where;

    public MySqlShowJobStatusStatement() {
    }

    /** 读取 MySqlShowJobStatusStatement 上保存的 sync 标志。 */
    public boolean isSync() {
        return sync;
    }

    /** 将 sync 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSync(boolean sync) {
        this.sync = sync;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 将当前 MySqlShowJobStatusStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 WHERE 筛选条件，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }

}
