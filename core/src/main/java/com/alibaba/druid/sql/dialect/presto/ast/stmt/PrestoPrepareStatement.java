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
package com.alibaba.druid.sql.dialect.presto.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.hive.ast.HiveInsertStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** presto 方言的 PREPARE 语句节点，保存名称节点、查询节点、insert。 */
public class PrestoPrepareStatement extends SQLStatementImpl implements PrestoSQLStatement {
    private SQLName name;
    private SQLSelect select;
    private HiveInsertStatement insert;

    public PrestoPrepareStatement() {
    }

    /** 初始化 PrestoPrepareStatement，保存名称节点。 */
    public PrestoPrepareStatement(SQLName name) {
        this.name = name;
        dbType = DbType.presto;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return select;
    }

    /** 把传入的 SQLSelect 直接保存为查询节点。 */
    public void setSelect(SQLSelect select) {
        this.select = select;
    }

    /** 取得 insert 对应的 HiveInsertStatement 子结构。 */
    public HiveInsertStatement getInsert() {
        return insert;
    }

    /** 把传入的 HiveInsertStatement 直接保存为 insert。 */
    public void setInsert(HiveInsertStatement insert) {
        this.insert = insert;
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof PrestoASTVisitor) {
            this.accept0((PrestoASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 PrestoPrepareStatement 交给 PrestoASTVisitor。访问器要求继续时，依次访问名称节点、查询节点、insert，最后回调 endVisit。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            if (this.select != null) {
                acceptChild(visitor, select);
            }
            if (this.insert != null) {
                acceptChild(visitor, insert);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点、查询节点、insert，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        if (this.select != null) {
            children.add(select);
        }
        if (this.insert != null) {
            children.add(insert);
        }
        return children;
    }
}
