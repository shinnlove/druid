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

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SUB PARTITION BY HASH 语法节点，保存表达式、键列或键值。 */
public class SQLSubPartitionByHash extends SQLSubPartitionBy {
    protected SQLExpr expr;

    // for aliyun ads
    private boolean key;

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLSubPartitionByHash，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 将当前 SQLSubPartitionByHash 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式、subPartitionsCount 计数，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
            acceptChild(visitor, subPartitionsCount);
        }
        visitor.endVisit(this);
    }

    /** 读取键列或键值，结果来自当前对象的 key 字段。 */
    public boolean isKey() {
        return key;
    }

    /** 更新键列或键值，后续读取使用当前字段 key。 */
    public void setKey(boolean key) {
        this.key = key;
    }

    /** 构造 SQLSubPartitionByHash 的副本，表达式使用各自的 clone 复制。 */
    public SQLSubPartitionByHash clone() {
        SQLSubPartitionByHash x = new SQLSubPartitionByHash();
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.key = key;
        return x;
    }

    public boolean isPartitionByColumn(long columnNameHashCode64) {
        return expr instanceof SQLName
                && ((SQLName) expr).nameHashCode64() == columnNameHashCode64;
    }
}
