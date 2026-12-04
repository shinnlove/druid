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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 OPEN 语句节点，保存 cursorName、列清单、forExpr 等。
 *
 * @author zz [455910092@qq.com]
 */
public class SQLOpenStatement extends SQLStatementImpl {
    //cursor name
    private SQLName cursorName;

    private final List<SQLExpr> columns = new ArrayList<SQLExpr>();

    private SQLExpr forExpr;

    private final List<SQLExpr> using = new ArrayList<SQLExpr>();

    public SQLOpenStatement() {
    }

    /** 取得 cursorName 对应的 SQLName 子结构。 */
    public SQLName getCursorName() {
        return cursorName;
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(cursorName)。 */
    public void setCursorName(String cursorName) {
        setCursorName(new SQLIdentifierExpr(cursorName));
    }

    /** 设置 cursorName，并把传入子节点的父引用指向当前 SQLOpenStatement，使其能回溯所属语法结构。 */
    public void setCursorName(SQLName cursorName) {
        if (cursorName != null) {
            cursorName.setParent(this);
        }
        this.cursorName = cursorName;
    }

    /** 将当前 SQLOpenStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 cursorName、forExpr、列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, cursorName);
            acceptChild(visitor, forExpr);
            acceptChild(visitor, columns);
        }
        visitor.endVisit(this);
    }

    /** 取得 forExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getFor() {
        return forExpr;
    }

    /** 设置 for，并把传入子节点的父引用指向当前 SQLOpenStatement，使其能回溯所属语法结构。 */
    public void setFor(SQLExpr forExpr) {
        if (forExpr != null) {
            forExpr.setParent(this);
        }
        this.forExpr = forExpr;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 返回对象持有的 using 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getUsing() {
        return using;
    }
}
