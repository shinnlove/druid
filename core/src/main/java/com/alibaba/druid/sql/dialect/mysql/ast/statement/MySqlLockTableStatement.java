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

import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLLockTableStatement;
import com.alibaba.druid.sql.dialect.h2.visitor.H2ASTVisitor;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 LOCK TABLE 语句节点，保存子项列表。 */
public class MySqlLockTableStatement extends MySqlStatementImpl implements SQLLockTableStatement {
    private List<Item> items = new ArrayList<Item>();

    /** 根据运行时类型分别处理 H2ASTVisitor，对应分支可在此方法中定位。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof H2ASTVisitor) {
            return;
        }
        super.accept0(visitor);
    }

    /** 将当前 MySqlLockTableStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, items);
        }
        visitor.endVisit(this);
    }

    /** 列举 mysql 方言节点的 LockType 取值，包括 READ、READ_LOCAL、WRITE 等。 */
    public static enum LockType {
        READ("READ"), READ_LOCAL("READ LOCAL"), WRITE("WRITE"), LOW_PRIORITY_WRITE("LOW_PRIORITY WRITE");

        public final String name;

        /** 初始化 LockType，保存名称节点。 */
        LockType(String name) {
            this.name = name;
        }
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return items;
    }

    /** 更新子项列表，后续读取使用当前字段 items。 */
    public void setItems(List<Item> items) {
        this.items = items;
    }

    /** mysql 方言的 ITEM 语法节点，保存表来源、lockType、提示列表。 */
    public static class Item extends MySqlObjectImpl {
        private SQLExprTableSource tableSource = new SQLExprTableSource();

        private LockType lockType;

        private List<SQLCommentHint> hints;

        /** 将当前 Item 交给 MySqlASTVisitor。访问器要求继续时，依次访问表来源，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, tableSource);
            }
            visitor.endVisit(this);
        }

        /** 取得表来源对应的 SQLExprTableSource 子结构。 */
        public SQLExprTableSource getTableSource() {
            return tableSource;
        }

        /** 设置表来源，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setTableSource(SQLExprTableSource tableSource) {
            if (tableSource != null) {
                tableSource.setParent(this);
            }
            this.tableSource = tableSource;
        }

        /** 取得 lockType 的 LockType 表示，供解析后的节点读取使用。 */
        public LockType getLockType() {
            return lockType;
        }

        /** 用传入的 LockType 替换当前 LockType 属性引用。 */
        public void setLockType(LockType lockType) {
            this.lockType = lockType;
        }

        /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
        public List<SQLCommentHint> getHints() {
            return hints;
        }

        /** 更新提示列表，后续读取使用当前字段 hints。 */
        public void setHints(List<SQLCommentHint> hints) {
            this.hints = hints;
        }
    }
}
