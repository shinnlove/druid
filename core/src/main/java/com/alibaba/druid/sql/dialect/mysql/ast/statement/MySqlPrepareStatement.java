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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 PREPARE 语句节点，保存名称节点、FROM 子句中的数据来源。 */
public class MySqlPrepareStatement extends MySqlStatementImpl {
    private SQLName name;
    private SQLExpr from;

    public MySqlPrepareStatement() {
    }

    /** 初始化 MySqlPrepareStatement，保存名称节点、FROM 子句中的数据来源。 */
    public MySqlPrepareStatement(SQLName name, SQLExpr from) {
        this.name = name;
        this.from = from;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLExpr 子结构。 */
    public SQLExpr getFrom() {
        return from;
    }

    /** 把传入的 SQLExpr 直接保存为 FROM 子句中的数据来源。 */
    public void setFrom(SQLExpr from) {
        this.from = from;
    }

    /** 将当前 MySqlPrepareStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、FROM 子句中的数据来源，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, from);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点、FROM 子句中的数据来源，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        if (this.from != null) {
            children.add(from);
        }
        return children;
    }
}
