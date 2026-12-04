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

import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.statement.SQLTableSourceImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

// just for alibaba mysql
/** mysql 方言的 UPDATE 表来源节点，保存 update。 */
public class MySqlUpdateTableSource extends SQLTableSourceImpl {
    private MySqlUpdateStatement update;

    /** 初始化 MySqlUpdateTableSource，保存 update。 */
    public MySqlUpdateTableSource(MySqlUpdateStatement update) {
        this.update = update;
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        }
        super.accept0(visitor);
    }

    /** 将当前 MySqlUpdateTableSource 交给 MySqlASTVisitor。访问器要求继续时，依次访问 update，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, update);
        }
        visitor.endVisit(this);
    }

    /** 取得 update 对应的 MySqlUpdateStatement 子结构。 */
    public MySqlUpdateStatement getUpdate() {
        return update;
    }

    /** 把传入的 MySqlUpdateStatement 直接保存为 update。 */
    public void setUpdate(MySqlUpdateStatement update) {
        this.update = update;
    }

    /** 构造 MySqlUpdateTableSource 的副本，flashback 使用各自的 clone 复制。 */
    @Override
    public MySqlUpdateTableSource clone() {
        MySqlUpdateTableSource x = new MySqlUpdateTableSource(this.update);

        x.setAlias(this.alias);

        if (this.flashback != null) {
            x.setFlashback(this.flashback.clone());
        }

        if (this.hints != null) {
            for (SQLHint e : this.hints) {
                SQLHint e2 = e.clone();
                e2.setParent(x);
                x.getHints().add(e2);
            }
        }

        return x;
    }

}
