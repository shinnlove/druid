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

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLE OPTION 语法节点，保存名称节点、值。 */
public class MySqlAlterTableOption extends MySqlObjectImpl implements SQLAlterTableItem {
    private String name;
    private SQLObject value;

    /** 以 name, new SQLIdentifierExpr(value) 委托给同类构造入口，复用其初始化逻辑。 */
    public MySqlAlterTableOption(String name, String value) {
        this(name, new SQLIdentifierExpr(value));
    }

    /** 初始化 MySqlAlterTableOption，保存名称节点。 */
    public MySqlAlterTableOption(String name, SQLObject value) {
        this.name = name;
        this.setValue(value);
    }

    public MySqlAlterTableOption() {
    }

    /** 将当前 MySqlAlterTableOption 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 取得值对应的 SQLObject 子结构。 */
    public SQLObject getValue() {
        return value;
    }

    /** 把传入的 SQLObject 直接保存为值。 */
    public void setValue(SQLObject value) {
        this.value = value;
    }

}
