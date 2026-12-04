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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER OUTLINE 语句节点，保存名称节点、resync、disable 等。 */
public class SQLAlterOutlineStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLExpr name;

    private boolean resync;
    private boolean disable;
    private boolean enable;

    public SQLAlterOutlineStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLAlterOutlineStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLAlterOutlineStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLAlterOutlineStatement，使其能回溯所属语法结构。 */
    public void setName(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 以子节点列表形式暴露名称节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        return children;
    }

    /** 读取 SQLAlterOutlineStatement 上保存的 resync 标志。 */
    public boolean isResync() {
        return resync;
    }

    /** 将 resync 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setResync(boolean resync) {
        this.resync = resync;
    }

    /** 读取 SQLAlterOutlineStatement 上保存的 disable 标志。 */
    public boolean isDisable() {
        return disable;
    }

    /** 将 disable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisable(boolean disable) {
        this.disable = disable;
    }

    /** 读取 SQLAlterOutlineStatement 上保存的 enable 标志。 */
    public boolean isEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(boolean enable) {
        this.enable = enable;
    }
}
