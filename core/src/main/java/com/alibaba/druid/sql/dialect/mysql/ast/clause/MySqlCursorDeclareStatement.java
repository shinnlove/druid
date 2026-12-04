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
package com.alibaba.druid.sql.dialect.mysql.ast.clause;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 CURSOR DECLARE 语句节点，保存 cursorName、查询节点。
 *
 * @author zz [455910092@qq.com]
 */
public class MySqlCursorDeclareStatement extends MySqlStatementImpl {
    //cursor name
    private SQLName cursorName;
    //select statement
    private SQLSelect select;

    /** 取得 cursorName 对应的 SQLName 子结构。 */
    public SQLName getCursorName() {
        return cursorName;
    }

    /** 设置 cursorName，并把传入子节点的父引用指向当前 MySqlCursorDeclareStatement，使其能回溯所属语法结构。 */
    public void setCursorName(SQLName cursorName) {
        if (cursorName != null) {
            cursorName.setParent(this);
        }
        this.cursorName = cursorName;
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(cursorName)。 */
    public void setCursorName(String cursorName) {
        this.setCursorName(new SQLIdentifierExpr(cursorName));
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return select;
    }

    /** 设置查询节点，并把传入子节点的父引用指向当前 MySqlCursorDeclareStatement，使其能回溯所属语法结构。 */
    public void setSelect(SQLSelect select) {
        if (select != null) {
            select.setParent(this);
        }
        this.select = select;
    }

    /** 将当前 MySqlCursorDeclareStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问查询节点，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, select);
        }
        visitor.endVisit(this);

    }

}
