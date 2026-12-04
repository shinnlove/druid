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

/** 通用 SQL 的 CREATE TRIGGER 语句节点，保存名称节点、orReplace、triggerType 等。 */
public class SQLCreateTriggerStatement extends SQLStatementImpl implements SQLCreateStatement {
    private SQLName name;
    private boolean orReplace;
    private TriggerType triggerType;

    private SQLName definer;

    private boolean update;
    private boolean delete;
    private boolean insert;

    private SQLExprTableSource on;

    private boolean forEachRow;

    private List<SQLName> updateOfColumns = new ArrayList<SQLName>();

    private SQLExpr when;
    private SQLStatement body;

    private String executeType;

    private SQLExpr executeFunc;

    public SQLCreateTriggerStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLCreateTriggerStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLCreateTriggerStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、updateOfColumns、ON 条件、WHEN 条件等，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, updateOfColumns);
            acceptChild(visitor, on);
            acceptChild(visitor, when);
            acceptChild(visitor, body);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点、updateOfColumns、ON 条件、WHEN 条件等，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        children.addAll(updateOfColumns);
        if (on != null) {
            children.add(on);
        }
        if (when != null) {
            children.add(when);
        }
        if (body != null) {
            children.add(body);
        }
        return children;
    }

    /** 取得 ON 条件对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getOn() {
        return on;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(on)。 */
    public void setOn(SQLName on) {
        this.setOn(new SQLExprTableSource(on));
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SQLCreateTriggerStatement，使其能回溯所属语法结构。 */
    public void setOn(SQLExprTableSource on) {
        if (on != null) {
            on.setParent(this);
        }
        this.on = on;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLCreateTriggerStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得主体对应的 SQLStatement 子结构。 */
    public SQLStatement getBody() {
        return body;
    }

    /** 设置主体，并把传入子节点的父引用指向当前 SQLCreateTriggerStatement，使其能回溯所属语法结构。 */
    public void setBody(SQLStatement body) {
        if (body != null) {
            body.setParent(this);
        }
        this.body = body;
    }

    /** 读取 SQLCreateTriggerStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
    }

    /** 取得 triggerType 的 TriggerType 表示，供解析后的节点读取使用。 */
    public TriggerType getTriggerType() {
        return triggerType;
    }

    /** 用传入的 TriggerType 替换当前 TriggerType 属性引用。 */
    public void setTriggerType(TriggerType triggerType) {
        this.triggerType = triggerType;
    }

    public List<TriggerEvent> getTriggerEvents() {
        return null;
    }

    /** 读取 SQLCreateTriggerStatement 上保存的 forEachRow 标志。 */
    public boolean isForEachRow() {
        return forEachRow;
    }

    /** 将 forEachRow 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForEachRow(boolean forEachRow) {
        this.forEachRow = forEachRow;
    }

    /** 读取 SQLCreateTriggerStatement 保存的 executeType 字符串。 */
    public String getExecuteType() {
        return executeType;
    }

    /** 将 executeType 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setExecuteType(String executeType) {
        this.executeType = executeType;
    }

    /** 取得 executeFunc 对应的 SQLExpr 子结构。 */
    public SQLExpr getExecuteFunc() {
        return executeFunc;
    }

    /** 把传入的 SQLExpr 直接保存为 executeFunc。 */
    public void setExecuteFunc(SQLExpr executeFunc) {
        this.executeFunc = executeFunc;
    }

    /** 返回对象持有的 updateOfColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getUpdateOfColumns() {
        return updateOfColumns;
    }

    /** 取得 WHEN 条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhen() {
        return when;
    }

    /** 设置 WHEN 条件，并把传入子节点的父引用指向当前 SQLCreateTriggerStatement，使其能回溯所属语法结构。 */
    public void setWhen(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.when = x;
    }

    /** 读取 SQLCreateTriggerStatement 上保存的 update 标志。 */
    public boolean isUpdate() {
        return update;
    }

    /** 将 update 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUpdate(boolean update) {
        this.update = update;
    }

    /** 读取 SQLCreateTriggerStatement 上保存的 delete 标志。 */
    public boolean isDelete() {
        return delete;
    }

    /** 将 delete 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDelete(boolean delete) {
        this.delete = delete;
    }

    /** 读取 SQLCreateTriggerStatement 上保存的 insert 标志。 */
    public boolean isInsert() {
        return insert;
    }

    /** 将 insert 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setInsert(boolean insert) {
        this.insert = insert;
    }

    /** 取得 definer 对应的 SQLName 子结构。 */
    public SQLName getDefiner() {
        return definer;
    }

    /** 设置 definer，并把传入子节点的父引用指向当前 SQLCreateTriggerStatement，使其能回溯所属语法结构。 */
    public void setDefiner(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.definer = x;
    }

    /** 返回 DDLObjectType.TRIGGER 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.TRIGGER;
    }

    /** 列举通用 SQL 节点的 TriggerType 取值，包括 BEFORE、AFTER、INSTEAD_OF。 */
    public static enum TriggerType {
        BEFORE, AFTER, INSTEAD_OF
    }

    /** 列举通用 SQL 节点的 TriggerEvent 取值，包括 INSERT、UPDATE、DELETE。 */
    public static enum TriggerEvent {
        INSERT, UPDATE, DELETE
    }
}
