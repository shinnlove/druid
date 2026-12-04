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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SHOW FUNCTIONS 语句节点，保存 LIKE 匹配条件、kind。 */
public class SQLShowFunctionsStatement extends SQLStatementImpl implements SQLShowStatement, SQLReplaceable {
    protected SQLExpr like;
    private SQLName kind;

    /** 取得 LIKE 匹配条件对应的 SQLExpr 子结构。 */
    public SQLExpr getLike() {
        return like;
    }

    /** 设置 LIKE 匹配条件，并把传入子节点的父引用指向当前 SQLShowFunctionsStatement，使其能回溯所属语法结构。 */
    public void setLike(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.like = x;
    }

    /** 取得 kind 对应的 SQLName 子结构。 */
    public SQLName getKind() {
        return kind;
    }

    /** 把传入的 SQLName 直接保存为 kind。 */
    public void setKind(SQLName kind) {
        this.kind = kind;
    }

    /** 将当前 SQLShowFunctionsStatement 交给 SQLASTVisitor。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (like != null) {
                like.accept(visitor);
            }
        }
    }

    /** 按原子节点引用定位可替换项，可更新 LIKE 匹配条件。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (like == expr) {
            setLike(target);
            return true;
        }

        return false;
    }
}
