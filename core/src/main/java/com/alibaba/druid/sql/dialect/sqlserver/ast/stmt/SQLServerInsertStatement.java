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
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerObject;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerOutput;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** sqlserver 方言的 SERVER INSERT 语句节点，保存 defaultValues、top、output。 */
public class SQLServerInsertStatement extends SQLInsertStatement implements SQLServerObject {
    private boolean defaultValues;

    private SQLTop top;

    private SQLServerOutput output;

    public SQLServerInsertStatement() {
        dbType = DbType.sqlserver;
    }

    /** 将当前节点内容复制到目标对象，top、output 使用各自的 clone 复制。 */
    public void cloneTo(SQLServerInsertStatement x) {
        super.cloneTo(x);
        x.defaultValues = defaultValues;
        if (top != null) {
            x.setTop(top.clone());
        }
        if (output != null) {
            x.setOutput(output.clone());
        }
    }

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 SQLServerInsertStatement 交给 SQLServerASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, getTop());
            this.acceptChild(visitor, getTableSource());
            this.acceptChild(visitor, getColumns());
            this.acceptChild(visitor, getOutput());
            this.acceptChild(visitor, getValuesList());
            this.acceptChild(visitor, getQuery());
        }

        visitor.endVisit(this);
    }

    /** 读取 SQLServerInsertStatement 上保存的 defaultValues 标志。 */
    public boolean isDefaultValues() {
        return defaultValues;
    }

    /** 将 defaultValues 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDefaultValues(boolean defaultValues) {
        this.defaultValues = defaultValues;
    }

    /** 取得 output 对应的 SQLServerOutput 子结构。 */
    public SQLServerOutput getOutput() {
        return output;
    }

    /** 把传入的 SQLServerOutput 直接保存为 output。 */
    public void setOutput(SQLServerOutput output) {
        this.output = output;
    }

    /** 取得 top 对应的 SQLTop 子结构。 */
    public SQLTop getTop() {
        return top;
    }

    /** 设置 top，并把传入子节点的父引用指向当前 SQLServerInsertStatement，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
            top.setParentheses(true);
        }
        this.top = top;
    }

    /** 新建 SQLServerInsertStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLServerInsertStatement clone() {
        SQLServerInsertStatement x = new SQLServerInsertStatement();
        cloneTo(x);
        return x;
    }
}
