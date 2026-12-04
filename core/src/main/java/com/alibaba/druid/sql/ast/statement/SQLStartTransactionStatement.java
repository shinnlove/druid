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
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 START TRANSACTION 语句节点，保存 consistentSnapshot、begin、work 等。 */
public class SQLStartTransactionStatement extends SQLStatementImpl {
    private boolean consistentSnapshot;

    private boolean begin;
    private boolean work;
    private SQLExpr name;

    private List<SQLCommentHint> hints;

    private IsolationLevel isolationLevel;
    private boolean readOnly;

    public SQLStartTransactionStatement() {
    }

    /** 初始化 SQLStartTransactionStatement，保存数据库方言。 */
    public SQLStartTransactionStatement(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取 SQLStartTransactionStatement 上保存的 consistentSnapshot 标志。 */
    public boolean isConsistentSnapshot() {
        return consistentSnapshot;
    }

    /** 将 consistentSnapshot 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setConsistentSnapshot(boolean consistentSnapshot) {
        this.consistentSnapshot = consistentSnapshot;
    }

    /** 读取 SQLStartTransactionStatement 上保存的 begin 标志。 */
    public boolean isBegin() {
        return begin;
    }

    /** 将 begin 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBegin(boolean begin) {
        this.begin = begin;
    }

    /** 读取 SQLStartTransactionStatement 上保存的 work 标志。 */
    public boolean isWork() {
        return work;
    }

    /** 将 work 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWork(boolean work) {
        this.work = work;
    }

    /** 取得 isolationLevel 对应的 SQLStartTransactionStatement.IsolationLevel 子结构。 */
    public SQLStartTransactionStatement.IsolationLevel getIsolationLevel() {
        return isolationLevel;
    }

    /** 把传入的 SQLStartTransactionStatement.IsolationLevel 直接保存为 isolationLevel。 */
    public void setIsolationLevel(SQLStartTransactionStatement.IsolationLevel isolationLevel) {
        this.isolationLevel = isolationLevel;
    }

    /** 将当前 SQLStartTransactionStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLStartTransactionStatement，使其能回溯所属语法结构。 */
    public void setName(SQLExpr name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 以子节点列表形式暴露名称节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        if (name != null) {
            return Collections.<SQLObject>singletonList(name);
        }
        return Collections.emptyList();
    }

    /** 读取 SQLStartTransactionStatement 上保存的 readOnly 标志。 */
    public boolean isReadOnly() {
        return readOnly;
    }

    /** 将 readOnly 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
    }

    /** 列举通用 SQL 节点的 IsolationLevel 取值，包括 SERIALIZABLE、REPEATABLE_READ、READ_COMMITTED 等。 */
    public static enum IsolationLevel {
        SERIALIZABLE("SERIALIZABLE"),
        REPEATABLE_READ("REPEATABLE READ"),
        READ_COMMITTED("READ COMMITTED"),
        READ_UNCOMMITTED("READ UNCOMMITTED");

        private final String text;

        /** 初始化 IsolationLevel，保存文本。 */
        IsolationLevel(String text) {
            this.text = text;
        }

        /** 读取文本，结果来自当前对象的 text 字段。 */
        public String getText() {
            return text;
        }
    }

}
