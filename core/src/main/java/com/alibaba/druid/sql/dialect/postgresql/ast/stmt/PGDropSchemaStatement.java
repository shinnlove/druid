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
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLDropStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** postgresql 方言的 DROP SCHEMA 语句节点，保存模式名、multipleNames、IF EXISTS 标志等。 */
public class PGDropSchemaStatement extends SQLStatementImpl implements PGSQLStatement, SQLDropStatement {
    private SQLName schemaName;
    private List<SQLName> multipleNames = new ArrayList<>();
    private boolean ifExists;
    private boolean cascade;
    private boolean restrict;

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return this.schemaName;
    }

    /** 把传入的 SQLName 直接保存为模式名。 */
    public void setSchemaName(SQLName schemaName) {
        this.schemaName = schemaName;
    }

    /** 返回对象持有的 multipleNames 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getMultipleNames() {
        return this.multipleNames;
    }

    /** 将 multipleNames 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setMultipleNames(List<SQLName> multipleNames) {
        this.multipleNames = multipleNames;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 读取 PGDropSchemaStatement 上保存的 restrict 标志。 */
    public boolean isRestrict() {
        return restrict;
    }

    /** 将 restrict 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGDropSchemaStatement 交给 PGASTVisitor。访问器要求继续时，依次访问模式名，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.schemaName);
        }
        visitor.endVisit(this);
    }
}
