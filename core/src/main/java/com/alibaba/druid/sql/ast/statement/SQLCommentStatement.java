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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 COMMENT 语句节点，保存 ON 条件、类型标记、注释。 */
public class SQLCommentStatement extends SQLStatementImpl {
    /** 列举通用 SQL 节点的 Type 取值，包括 TABLE、COLUMN、INDEX 等。 */
    public static enum Type {
        TABLE, COLUMN, INDEX, VIEW
    }

    private SQLExprTableSource on;
    private Type type;
    private SQLExpr comment;

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 把传入的 SQLExpr 直接保存为注释。 */
    public void setComment(SQLExpr comment) {
        this.comment = comment;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public Type getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(Type type) {
        this.type = type;
    }

    /** 取得 ON 条件对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getOn() {
        return on;
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SQLCommentStatement，使其能回溯所属语法结构。 */
    public void setOn(SQLExprTableSource on) {
        if (on != null) {
            on.setParent(this);
        }
        this.on = on;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(on)。 */
    public void setOn(SQLName on) {
        this.setOn(new SQLExprTableSource(on));
    }

    /** 将当前 SQLCommentStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 ON 条件、注释，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, on);
            acceptChild(visitor, comment);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 ON 条件、注释，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (on != null) {
            children.add(on);
        }
        if (comment != null) {
            children.add(comment);
        }
        return children;
    }
}
