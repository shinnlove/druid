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
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 EVENT SCHEDULE 语法节点，保存 at、every、starts 等。 */
public class MySqlEventSchedule extends MySqlObjectImpl {
    private SQLExpr at;
    private SQLExpr every;
    private SQLExpr starts;
    private SQLExpr ends;

    /** 将当前 MySqlEventSchedule 交给 MySqlASTVisitor。访问器要求继续时，依次访问 at、every、starts、ends，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, at);
            acceptChild(visitor, every);
            acceptChild(visitor, starts);
            acceptChild(visitor, ends);
        }
        visitor.endVisit(this);
    }

    /** 取得 at 对应的 SQLExpr 子结构。 */
    public SQLExpr getAt() {
        return at;
    }

    /** 设置 at，并把传入子节点的父引用指向当前 MySqlEventSchedule，使其能回溯所属语法结构。 */
    public void setAt(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.at = x;
    }

    /** 取得 every 对应的 SQLExpr 子结构。 */
    public SQLExpr getEvery() {
        return every;
    }

    /** 设置 every，并把传入子节点的父引用指向当前 MySqlEventSchedule，使其能回溯所属语法结构。 */
    public void setEvery(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.every = x;
    }

    /** 取得 starts 对应的 SQLExpr 子结构。 */
    public SQLExpr getStarts() {
        return starts;
    }

    /** 设置 starts，并把传入子节点的父引用指向当前 MySqlEventSchedule，使其能回溯所属语法结构。 */
    public void setStarts(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.starts = x;
    }

    /** 取得 ends 对应的 SQLExpr 子结构。 */
    public SQLExpr getEnds() {
        return ends;
    }

    /** 设置 ends，并把传入子节点的父引用指向当前 MySqlEventSchedule，使其能回溯所属语法结构。 */
    public void setEnds(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.ends = x;
    }
}
