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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 CURRENT OF CURSOR 表达式节点，保存 cursorName。 */
public class SQLCurrentOfCursorExpr extends SQLExprImpl implements SQLReplaceable {
    private SQLName cursorName;

    public SQLCurrentOfCursorExpr() {
    }

    /** 初始化 SQLCurrentOfCursorExpr，保存 cursorName。 */
    public SQLCurrentOfCursorExpr(SQLName cursorName) {
        this.cursorName = cursorName;
    }

    /** 构造 SQLCurrentOfCursorExpr 的副本，cursorName 使用各自的 clone 复制。 */
    public SQLCurrentOfCursorExpr clone() {
        SQLCurrentOfCursorExpr x = new SQLCurrentOfCursorExpr();
        if (cursorName != null) {
            x.setCursorName(cursorName.clone());
        }
        return x;
    }

    /** 取得 cursorName 对应的 SQLName 子结构。 */
    public SQLName getCursorName() {
        return cursorName;
    }

    /** 设置 cursorName，并把传入子节点的父引用指向当前 SQLCurrentOfCursorExpr，使其能回溯所属语法结构。 */
    public void setCursorName(SQLName cursorName) {
        if (cursorName != null) {
            cursorName.setParent(this);
        }
        this.cursorName = cursorName;
    }

    @Override
    public void output(StringBuilder buf) {
        buf.append("CURRENT OF ");
        cursorName.output(buf);
    }

    /** 将当前 SQLCurrentOfCursorExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (cursorName != null) {
                cursorName.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 cursorName，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.cursorName);
    }

    /** 按 cursorName 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((cursorName == null) ? 0 : cursorName.hashCode());
        return result;
    }

    /** 比较节点时使用 cursorName。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLCurrentOfCursorExpr other = (SQLCurrentOfCursorExpr) obj;
        if (cursorName == null) {
            if (other.cursorName != null) {
                return false;
            }
        } else if (!cursorName.equals(other.cursorName)) {
            return false;
        }
        return true;
    }

    /** 按原子节点引用定位可替换项，可更新 cursorName。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.cursorName == expr) {
            setCursorName((SQLName) target);
            return true;
        }
        return false;
    }
}
