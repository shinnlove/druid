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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/**
 * 通用 SQL 的 CLOSE 语句节点，保存 cursorName。
 *
 * MySql cursor close statement
 *
 * @author zz [455910092@qq.com]
 */
public class SQLCloseStatement extends SQLStatementImpl {
    //cursor name
    private SQLName cursorName;

    /** 取得 cursorName 对应的 SQLName 子结构。 */
    public SQLName getCursorName() {
        return cursorName;
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(cursorName)。 */
    public void setCursorName(String cursorName) {
        setCursorName(new SQLIdentifierExpr(cursorName));
    }

    /** 设置 cursorName，并把传入子节点的父引用指向当前 SQLCloseStatement，使其能回溯所属语法结构。 */
    public void setCursorName(SQLName cursorName) {
        if (cursorName != null) {
            cursorName.setParent(this);
        }
        this.cursorName = cursorName;
    }

    /** 将当前 SQLCloseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 cursorName，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, cursorName);
        }
        visitor.endVisit(this);

    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>emptyList();
    }
}
