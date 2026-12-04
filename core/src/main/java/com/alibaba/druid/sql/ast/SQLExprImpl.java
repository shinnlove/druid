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
package com.alibaba.druid.sql.ast;

import java.util.List;

/** 通用 SQL 的 EXPR 表达式节点，保存 parenthesized、parenthesizedCount 计数。 */
public abstract class SQLExprImpl extends SQLObjectImpl implements SQLExpr {
    protected boolean parenthesized;
    protected int parenthesizedCount;
    public SQLExprImpl() {
    }

    /** 读取 SQLExprImpl 上保存的 parenthesized 标志。 */
    public boolean isParenthesized() {
        return parenthesized;
    }

    public void setParenthesized(boolean parenthesized) {
        this.parenthesized = parenthesized;
        if (parenthesized) {
            parenthesizedCount++;
        } else {
            parenthesizedCount--;
        }
    }

    /** 读取 parenthesizedCount 计数，结果来自当前对象的 parenthesizedCount 字段。 */
    public int getParenthesizedCount() {
        return parenthesizedCount;
    }

    /** 更新 parenthesizedCount 计数，后续读取使用当前字段 parenthesizedCount。 */
    public void setParenthesizedCount(int parenthesizedCount) {
        this.parenthesizedCount = parenthesizedCount;
    }

    public void increaseParenthesizedCount() {
        this.parenthesizedCount++;
    }

    public abstract boolean equals(Object o);

    public abstract int hashCode();

    public abstract SQLExpr clone();

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    protected void cloneTo(SQLExprImpl x) {
        super.cloneTo(x);
        x.parenthesized = this.parenthesized;
        x.parenthesizedCount = this.parenthesizedCount;
    }

    public SQLDataType computeDataType() {
        return null;
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return null;
    }

}
