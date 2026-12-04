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

import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributesImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARTITION VALUE 语法节点，保存运算符、子项列表。 */
public class SQLPartitionValue extends OracleSegmentAttributesImpl {
    protected Operator operator;
    protected final List<SQLExpr> items = new ArrayList<SQLExpr>();

    public SQLPartitionValue() {
    }

    /** 初始化 SQLPartitionValue，保存运算符。 */
    public SQLPartitionValue(Operator operator) {
        super();
        this.operator = operator;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLPartitionValue，使其能回溯所属语法结构。 */
    public void addItem(SQLExpr item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 读取运算符，结果来自当前对象的 operator 字段。 */
    public Operator getOperator() {
        return operator;
    }

    /** 列举通用 SQL 节点的 Operator 取值，包括 LessThan、LessThanEqual、Equal 等。 */
    public enum Operator {
        LessThan,
        LessThanEqual,
        Equal,
        In,
        List,
        StartEndEvery,
        FixedRange
    }

    /** 将当前 SQLPartitionValue 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getItems());
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLPartitionValue 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLPartitionValue clone() {
        SQLPartitionValue x = new SQLPartitionValue(operator);

        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }

        return x;
    }
}
