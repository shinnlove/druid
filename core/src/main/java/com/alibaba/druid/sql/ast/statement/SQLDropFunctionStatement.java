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
import com.alibaba.druid.sql.ast.SQLParameter;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/** 通用 SQL 的 DROP FUNCTION 语句节点，保存名称节点、IF EXISTS 标志、参数列表等。 */
public class SQLDropFunctionStatement extends SQLStatementImpl implements SQLDropStatement, SQLReplaceable {
    private SQLName name;
    private boolean ifExists;
    protected List<SQLParameter> parameters;
    private boolean temporary;

    public SQLDropFunctionStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropFunctionStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLDropFunctionStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、参数列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, parameters);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLDropFunctionStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getParameters() {
        return parameters;
    }

    /** 更新参数列表，后续读取使用当前字段 parameters。 */
    public void setParameters(List<SQLParameter> parameters) {
        this.parameters = parameters;
    }

    /** 读取临时对象标志，结果来自当前对象的 temporary 字段。 */
    public boolean isTemporary() {
        return temporary;
    }

    /** 更新临时对象标志，后续读取使用当前字段 temporary。 */
    public void setTemporary(boolean temporary) {
        this.temporary = temporary;
    }

    /** 按原子节点引用定位可替换项，可更新名称节点。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (name == expr) {
            setName((SQLName) target);
            return true;
        }

        return false;
    }

}
