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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 DECLARE 语句节点，保存子项列表。 */
public class SQLDeclareStatement extends SQLStatementImpl {
    protected List<SQLDeclareItem> items = new ArrayList<SQLDeclareItem>();

    public SQLDeclareStatement() {
    }

    public SQLDeclareStatement(SQLName name, SQLDataType dataType) {
        this.addItem(new SQLDeclareItem(name, dataType));
    }

    public SQLDeclareStatement(SQLName name, SQLDataType dataType, SQLExpr value) {
        this.addItem(new SQLDeclareItem(name, dataType, value));
    }

    /** 将当前 SQLDeclareStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, items);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLDeclareItem> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLDeclareStatement，使其能回溯所属语法结构。 */
    public void addItem(SQLDeclareItem item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }
}
