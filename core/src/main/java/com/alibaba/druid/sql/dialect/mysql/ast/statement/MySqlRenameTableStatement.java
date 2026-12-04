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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 RENAME TABLE 语句节点，保存子项列表。 */
public class MySqlRenameTableStatement extends MySqlStatementImpl implements SQLAlterStatement {
    private List<Item> items = new ArrayList<Item>(2);

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 MySqlRenameTableStatement，使其能回溯所属语法结构。 */
    public void addItem(Item item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 将当前 MySqlRenameTableStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, items);
        }
        visitor.endVisit(this);
    }

    /** mysql 方言的 ITEM 语法节点，保存名称节点、to。 */
    public static class Item extends MySqlObjectImpl {
        private SQLName name;
        private SQLName to;

        /** 取得名称节点对应的 SQLName 子结构。 */
        public SQLName getName() {
            return name;
        }

        /** 把传入的 SQLName 直接保存为名称节点。 */
        public void setName(SQLName name) {
            this.name = name;
        }

        /** 取得 to 对应的 SQLName 子结构。 */
        public SQLName getTo() {
            return to;
        }

        /** 把传入的 SQLName 直接保存为 to。 */
        public void setTo(SQLName to) {
            this.to = to;
        }

        /** 将当前 Item 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、to，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, name);
                acceptChild(visitor, to);
            }
            visitor.endVisit(this);
        }

    }
}
