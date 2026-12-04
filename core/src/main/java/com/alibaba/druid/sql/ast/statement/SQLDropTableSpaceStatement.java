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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 DROP TABLE SPACE 语句节点，保存名称节点、IF EXISTS 标志、存储引擎。 */
public class SQLDropTableSpaceStatement extends SQLStatementImpl implements SQLDropStatement, SQLReplaceable {
    private SQLName name;
    private boolean ifExists;
    private SQLExpr engine;

    public SQLDropTableSpaceStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropTableSpaceStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLDropTableSpaceStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLDropTableSpaceStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public String getTableSpaceName() {
        if (name == null) {
            return null;
        }

        if (name instanceof SQLName) {
            return name.getSimpleName();
        }

        return null;
    }

    /** 取得存储引擎对应的 SQLExpr 子结构。 */
    public SQLExpr getEngine() {
        return engine;
    }

    /** 设置存储引擎，并把传入子节点的父引用指向当前 SQLDropTableSpaceStatement，使其能回溯所属语法结构。 */
    public void setEngine(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.engine = x;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 按原子节点引用定位可替换项，可更新名称节点。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (name == expr) {
            setName((SQLName) target);
            return true;
        }

        return false;
    }

    /** 返回 DDLObjectType.TABLE_SPACE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.TABLE_SPACE;
    }
}
