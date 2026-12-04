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
package com.alibaba.druid.sql.dialect.sqlserver.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.statement.SQLUpdateStatement;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerOutput;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatement;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** sqlserver 方言的 SERVER UPDATE 语句节点，保存 top、output。 */
public class SQLServerUpdateStatement extends SQLUpdateStatement implements SQLServerStatement {
    private SQLTop top;
    private SQLServerOutput output;

    /** 构造时将 sqlserver 方言传给父类作为解析或输出上下文。 */
    public SQLServerUpdateStatement() {
        super(DbType.sqlserver);
    }

    /** 取得 top 对应的 SQLTop 子结构。 */
    public SQLTop getTop() {
        return top;
    }

    /** 设置 top，并把传入子节点的父引用指向当前 SQLServerUpdateStatement，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
            top.setParentheses(true);
        }
        this.top = top;
    }

    /** 取得 output 对应的 SQLServerOutput 子结构。 */
    public SQLServerOutput getOutput() {
        return output;
    }

    /** 设置 output，并把传入子节点的父引用指向当前 SQLServerUpdateStatement，使其能回溯所属语法结构。 */
    public void setOutput(SQLServerOutput output) {
        if (output != null) {
            output.setParent(this);
        }
        this.output = output;
    }

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 SQLServerUpdateStatement 交给 SQLServerASTVisitor。访问器要求继续时，依次访问 top、表来源、子项列表、output 等，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, top);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, items);
            acceptChild(visitor, output);
            acceptChild(visitor, from);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }

}
