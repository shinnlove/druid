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
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 DROP INDEX 语句节点，保存索引名、表名、算法选项等。 */
public class SQLDropIndexStatement extends SQLStatementImpl implements SQLDropStatement, SQLReplaceable {
    private SQLName indexName;
    private SQLExprTableSource tableName;

    private SQLExpr algorithm;
    private SQLExpr lockOption;
    private boolean ifExists;

    public SQLDropIndexStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropIndexStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得索引名对应的 SQLName 子结构。 */
    public SQLName getIndexName() {
        return indexName;
    }

    /** 把传入的 SQLName 直接保存为索引名。 */
    public void setIndexName(SQLName indexName) {
        this.indexName = indexName;
    }

    /** 取得表名对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableName() {
        return tableName;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(tableName)。 */
    public void setTableName(SQLName tableName) {
        this.setTableName(new SQLExprTableSource(tableName));
    }

    /** 把传入的 SQLExprTableSource 直接保存为表名。 */
    public void setTableName(SQLExprTableSource tableName) {
        this.tableName = tableName;
    }

    /** 取得算法选项对应的 SQLExpr 子结构。 */
    public SQLExpr getAlgorithm() {
        return algorithm;
    }

    /** 设置算法选项，并把传入子节点的父引用指向当前 SQLDropIndexStatement，使其能回溯所属语法结构。 */
    public void setAlgorithm(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.algorithm = x;
    }

    /** 取得 lockOption 对应的 SQLExpr 子结构。 */
    public SQLExpr getLockOption() {
        return lockOption;
    }

    /** 设置 lockOption，并把传入子节点的父引用指向当前 SQLDropIndexStatement，使其能回溯所属语法结构。 */
    public void setLockOption(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.lockOption = x;
    }

    /** 将当前 SQLDropIndexStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问索引名、表名、算法选项、lockOption，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, indexName);
            acceptChild(visitor, tableName);
            acceptChild(visitor, algorithm);
            acceptChild(visitor, lockOption);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露索引名、表名，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (indexName != null) {
            children.add(indexName);
        }
        if (tableName != null) {
            children.add(tableName);
        }
        return children;
    }

    /** 按原子节点引用定位可替换项，可更新索引名、算法选项、lockOption。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (indexName == expr) {
            setIndexName((SQLName) target);
            return true;
        }

        if (algorithm == expr) {
            setAlgorithm(target);
            return true;
        }

        if (lockOption == expr) {
            setLockOption(target);
            return true;
        }

        return false;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 返回 DDLObjectType.INDEX 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.INDEX;
    }
}
