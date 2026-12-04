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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.HashMap;
import java.util.Map;

/** mysql 方言的 CREATE EXTERNAL CATALOG 语句节点，保存名称节点、IF NOT EXISTS 标志、properties 等。 */
public class MySqlCreateExternalCatalogStatement extends MySqlStatementImpl implements SQLAlterStatement {
    private SQLName name;

    private boolean ifNotExists;

    private Map<SQLName, SQLName> properties = new HashMap<SQLName, SQLName>();
    private SQLName comment;

    public MySqlCreateExternalCatalogStatement() {
        setDbType(DbType.mysql);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MySqlCreateExternalCatalogStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得注释对应的 SQLName 子结构。 */
    public SQLName getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 MySqlCreateExternalCatalogStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLName comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 返回对象持有的 properties 映射，调用方取得的是同一个容器引用。 */
    public Map<SQLName, SQLName> getProperties() {
        return properties;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 将当前 MySqlCreateExternalCatalogStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、注释，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, comment);
        }
        visitor.endVisit(this);
    }
}
