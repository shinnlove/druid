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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 ALTER DATABASE 语句节点，保存名称节点、upgradeDataDirectoryName、character 等。 */
public class SQLAlterDatabaseStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLName name;
    private boolean upgradeDataDirectoryName;
    private SQLAlterCharacter character;

    private SQLAlterDatabaseItem item;

    private List<SQLAssignItem> properties = new ArrayList<SQLAssignItem>();

    public SQLAlterDatabaseStatement() {
    }

    public SQLAlterDatabaseStatement(DbType dbType) {
        this.setDbType(dbType);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLAlterDatabaseStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 character 对应的 SQLAlterCharacter 子结构。 */
    public SQLAlterCharacter getCharacter() {
        return character;
    }

    /** 设置 character，并把传入子节点的父引用指向当前 SQLAlterDatabaseStatement，使其能回溯所属语法结构。 */
    public void setCharacter(SQLAlterCharacter character) {
        if (character != null) {
            character.setParent(this);
        }
        this.character = character;
    }

    /** 读取 SQLAlterDatabaseStatement 上保存的 upgradeDataDirectoryName 标志。 */
    public boolean isUpgradeDataDirectoryName() {
        return upgradeDataDirectoryName;
    }

    /** 将 upgradeDataDirectoryName 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUpgradeDataDirectoryName(boolean upgradeDataDirectoryName) {
        this.upgradeDataDirectoryName = upgradeDataDirectoryName;
    }

    /** 将当前 SQLAlterDatabaseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得子项对应的 SQLAlterDatabaseItem 子结构。 */
    public SQLAlterDatabaseItem getItem() {
        return item;
    }

    /** 把传入的 SQLAlterDatabaseItem 直接保存为子项。 */
    public void setItem(SQLAlterDatabaseItem item) {
        this.item = item;
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }

    /** 以子节点列表形式暴露名称节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(name);
    }
}
