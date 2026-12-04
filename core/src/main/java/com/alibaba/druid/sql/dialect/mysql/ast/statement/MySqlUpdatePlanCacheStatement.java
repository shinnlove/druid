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

import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 UPDATE PLAN CACHE 语句节点，保存 formSelect、toSelect。 */
public class MySqlUpdatePlanCacheStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLSelect formSelect;
    private SQLSelect toSelect;

    /** 取得 formSelect 对应的 SQLSelect 子结构。 */
    public SQLSelect getFormSelect() {
        return formSelect;
    }

    /** 把传入的 SQLSelect 直接保存为 formSelect。 */
    public void setFormSelect(SQLSelect formSelect) {
        this.formSelect = formSelect;
    }

    /** 取得 toSelect 对应的 SQLSelect 子结构。 */
    public SQLSelect getToSelect() {
        return toSelect;
    }

    /** 把传入的 SQLSelect 直接保存为 toSelect。 */
    public void setToSelect(SQLSelect toSelect) {
        this.toSelect = toSelect;
    }

    /** 将当前 MySqlUpdatePlanCacheStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 formSelect、toSelect，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, formSelect);
            acceptChild(visitor, toSelect);
        }
        visitor.endVisit(this);
    }
}
