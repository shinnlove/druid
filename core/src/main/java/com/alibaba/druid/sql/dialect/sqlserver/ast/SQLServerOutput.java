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
package com.alibaba.druid.sql.dialect.sqlserver.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** sqlserver 方言的 SERVER OUTPUT 语法节点，保存 INTO 目标、列清单、投影列清单。 */
public class SQLServerOutput extends SQLServerObjectImpl {
    protected SQLExprTableSource into;

    protected final List<SQLExpr> columns = new ArrayList<SQLExpr>();

    protected final List<SQLSelectItem> selectList = new ArrayList<SQLSelectItem>();

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) v);
        }
    }

    /** 将当前 SQLServerOutput 交给 SQLServerASTVisitor。访问器要求继续时，依次访问投影列清单、INTO 目标、列清单，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, selectList);
            this.acceptChild(visitor, into);
            this.acceptChild(visitor, columns);
        }

        visitor.endVisit(this);
    }

    /** 取得 INTO 目标对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getInto() {
        return into;
    }

    /** 把传入的 SQLExprTableSource 直接保存为 INTO 目标。 */
    public void setInto(SQLExprTableSource into) {
        this.into = into;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 返回对象持有的 selectList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectItem> getSelectList() {
        return selectList;
    }

    /** 构造 SQLServerOutput 的副本，INTO 目标、c 使用各自的 clone 复制。 */
    public SQLServerOutput clone() {
        SQLServerOutput x = new SQLServerOutput();
        if (into != null) {
            x.setInto(into.clone());
        }
        for (SQLExpr c : columns) {
            SQLExpr c2 = c.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }
        for (SQLSelectItem item : selectList) {
            SQLSelectItem item2 = item.clone();
            item2.setParent(x);
            x.selectList.add(item2);
        }
        return x;
    }
}
