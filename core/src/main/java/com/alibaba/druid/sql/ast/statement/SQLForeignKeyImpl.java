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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 FOREIGN KEY 语法节点，保存 referencedTable、referencingColumns、referencedColumns 等。 */
public class SQLForeignKeyImpl extends SQLConstraintImpl implements SQLForeignKeyConstraint {
    private SQLExprTableSource referencedTable;
    private List<SQLName> referencingColumns = new ArrayList<SQLName>();
    private List<SQLName> referencedColumns = new ArrayList<SQLName>();
    private boolean onDeleteCascade;
    private boolean onDeleteSetNull;
    private boolean disableNovalidate;

    private boolean hasConstraint;
    private boolean notEnforced;

    public SQLForeignKeyImpl() {
    }

    /** 读取 SQLForeignKeyImpl 上保存的 hasConstraint 标志。 */
    public boolean isHasConstraint() {
        return hasConstraint;
    }

    /** 将 hasConstraint 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHasConstraint(boolean hasConstraint) {
        this.hasConstraint = hasConstraint;
    }

    /** 返回对象持有的 referencingColumns 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<SQLName> getReferencingColumns() {
        return referencingColumns;
    }

    /** 取得 referencedTable 对应的 SQLExprTableSource 子结构。 */
    @Override
    public SQLExprTableSource getReferencedTable() {
        return referencedTable;
    }

    /** 本方法向 accept0 等本类调用点返回 SQLName。 */
    @Override
    public SQLName getReferencedTableName() {
        if (referencedTable == null) {
            return null;
        }
        return referencedTable.getName();
    }

    @Override
    public void setReferencedTableName(SQLName value) {
        if (value == null) {
            this.referencedTable = null;
            return;
        }
        this.setReferencedTable(new SQLExprTableSource(value));
    }

    /** 设置 referencedTable，并把传入子节点的父引用指向当前 SQLForeignKeyImpl，使其能回溯所属语法结构。 */
    public void setReferencedTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.referencedTable = x;
    }

    /** 返回对象持有的 referencedColumns 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<SQLName> getReferencedColumns() {
        return referencedColumns;
    }

    /** 读取 SQLForeignKeyImpl 上保存的 onDeleteCascade 标志。 */
    public boolean isOnDeleteCascade() {
        return onDeleteCascade;
    }

    /** 将 onDeleteCascade 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnDeleteCascade(boolean onDeleteCascade) {
        this.onDeleteCascade = onDeleteCascade;
    }

    /** 读取 SQLForeignKeyImpl 上保存的 onDeleteSetNull 标志。 */
    public boolean isOnDeleteSetNull() {
        return onDeleteSetNull;
    }

    /** 将 onDeleteSetNull 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnDeleteSetNull(boolean onDeleteSetNull) {
        this.onDeleteSetNull = onDeleteSetNull;
    }

    /** 读取 SQLForeignKeyImpl 上保存的 disableNovalidate 标志。 */
    public boolean isDisableNovalidate() {
        return disableNovalidate;
    }

    /** 将 disableNovalidate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisableNovalidate(boolean disableNovalidate) {
        this.disableNovalidate = disableNovalidate;
    }

    /** 将当前 SQLForeignKeyImpl 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getReferencedTableName());
            acceptChild(visitor, this.getReferencingColumns());
            acceptChild(visitor, this.getReferencedColumns());
        }
        visitor.endVisit(this);
    }

    /** 将当前节点内容复制到目标对象，referencedTable、列节点使用各自的 clone 复制。 */
    public void cloneTo(SQLForeignKeyImpl x) {
        super.cloneTo(x);

        if (referencedTable != null) {
            x.setReferencedTable(referencedTable.clone());
        }

        for (SQLName column : referencingColumns) {
            SQLName columnClone = column.clone();
            columnClone.setParent(x);
            x.getReferencingColumns().add(columnClone);
        }

        for (SQLName column : referencedColumns) {
            SQLName columnClone = column.clone();
            columnClone.setParent(x);
            x.getReferencedColumns().add(columnClone);
        }
    }

    /** 新建 SQLForeignKeyImpl，交给 cloneTo 复制节点内容后返回。 */
    public SQLForeignKeyImpl clone() {
        SQLForeignKeyImpl x = new SQLForeignKeyImpl();
        cloneTo(x);
        return x;
    }

    /** 读取 SQLForeignKeyImpl 上保存的 notEnforced 标志。 */
    public boolean isNotEnforced() {
        return notEnforced;
    }

    /** 将 notEnforced 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNotEnforced(boolean notEnforced) {
        this.notEnforced = notEnforced;
    }

    /** 列举通用 SQL 节点的 Match 取值，包括 FULL、PARTIAL、SIMPLE。 */
    public static enum Match {
        FULL("FULL"), PARTIAL("PARTIAL"), SIMPLE("SIMPLE");

        public final String name;
        public final String nameLCase;

        /** 初始化 Match，保存名称节点。 */
        Match(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }

    /** 列举通用 SQL 节点的 On 取值，包括 DELETE、UPDATE。 */
    public static enum On {
        DELETE("DELETE"),
        UPDATE("UPDATE");

        public final String name;
        public final String nameLCase;

        /** 初始化 On，保存名称节点。 */
        On(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }

    /** 列举通用 SQL 节点的 Option 取值，包括 RESTRICT、CASCADE、SET_NULL 等。 */
    public static enum Option {
        RESTRICT("RESTRICT"), CASCADE("CASCADE"), SET_NULL("SET NULL"), NO_ACTION("NO ACTION"), SET_DEFAULT("SET DEFAULT");

        public final String name;
        public final String nameLCase;

        /** 初始化 Option，保存名称节点。 */
        Option(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }

        /** 读取名称节点，结果来自当前对象的 name 字段。 */
        public String getText() {
            return name;
        }

    }
}
