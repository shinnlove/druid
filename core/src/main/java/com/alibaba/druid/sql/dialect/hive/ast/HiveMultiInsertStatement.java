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
package com.alibaba.druid.sql.dialect.hive.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.ast.statement.SQLWithSubqueryClause;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** hive 方言的 MULTI INSERT 语句节点，保存 with、FROM 子句中的数据来源、子项列表。 */
public class HiveMultiInsertStatement extends SQLStatementImpl {
    protected SQLWithSubqueryClause with;
    private SQLTableSource from;

    private List<HiveInsert> items = new ArrayList<HiveInsert>();

    /** 构造时将 hive 方言传给父类作为解析或输出上下文。 */
    public HiveMultiInsertStatement() {
        super(DbType.hive);
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 HiveMultiInsertStatement，使其能回溯所属语法结构。 */
    public void setFrom(SQLTableSource x) {
        if (x != null) {
            x.setParent(this);
        }

        this.from = x;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLTableSource 子结构。 */
    public SQLTableSource getFrom() {
        return from;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<HiveInsert> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 HiveMultiInsertStatement，使其能回溯所属语法结构。 */
    public void addItem(HiveInsert item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 将通用访问器分派到 HiveASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        } else {
            acceptChild(visitor, with);
            acceptChild(visitor, from);
            acceptChild(visitor, items);
        }
    }

    /** 将当前 HiveMultiInsertStatement 交给 HiveASTVisitor。访问器要求继续时，依次访问 with、FROM 子句中的数据来源、子项列表，最后回调 endVisit。 */
    public void accept0(HiveASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, with);
            acceptChild(visitor, from);
            acceptChild(visitor, items);
        }
        visitor.endVisit(this);
    }

    /** 取得 with 对应的 SQLWithSubqueryClause 子结构。 */
    public SQLWithSubqueryClause getWith() {
        return with;
    }

    /** 设置 with，并把传入子节点的父引用指向当前 HiveMultiInsertStatement，使其能回溯所属语法结构。 */
    public void setWith(SQLWithSubqueryClause with) {
        if (with != null) {
            with.setParent(this);
        }
        this.with = with;
    }
}
