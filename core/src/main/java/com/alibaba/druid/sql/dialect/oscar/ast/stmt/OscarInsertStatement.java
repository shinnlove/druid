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
package com.alibaba.druid.sql.dialect.oscar.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.ast.statement.SQLUpdateSetItem;
import com.alibaba.druid.sql.dialect.oscar.visitor.OscarASTVisitor;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGInsertStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oscar 方言的 INSERT 语句节点，保存 valuesList 列表、returning、defaultValues 等。 */
public class OscarInsertStatement extends SQLInsertStatement implements OscarStatement {
    private List<ValuesClause> valuesList = new ArrayList<ValuesClause>();
    private SQLExpr returning;
    private boolean defaultValues;

    private List<SQLExpr> onConflictTarget;
    private SQLName onConflictConstraint;
    private SQLExpr onConflictWhere;
    private SQLExpr onConflictUpdateWhere;
    private boolean onConflictDoNothing;
    private List<SQLUpdateSetItem> onConflictUpdateSetItems;

    public OscarInsertStatement() {
        dbType = DbType.oscar;
    }

    /** 将当前节点内容复制到目标对象，v、returning 使用各自的 clone 复制。 */
    public void cloneTo(OscarInsertStatement x) {
        super.cloneTo(x);
        for (ValuesClause v : valuesList) {
            ValuesClause v2 = v.clone();
            v2.setParent(x);
            x.valuesList.add(v2);
        }
        if (returning != null) {
            x.setReturning(returning.clone());
        }
        x.defaultValues = defaultValues;
    }

    /** 取得 returning 对应的 SQLExpr 子结构。 */
    public SQLExpr getReturning() {
        return returning;
    }

    /** 把传入的 SQLExpr 直接保存为 returning。 */
    public void setReturning(SQLExpr returning) {
        this.returning = returning;
    }

    public ValuesClause getValues() {
        if (valuesList.isEmpty()) {
            return null;
        }
        return valuesList.get(0);
    }

    public void setValues(ValuesClause values) {
        if (valuesList.isEmpty()) {
            valuesList.add(values);
        } else {
            valuesList.set(0, values);
        }
    }

    /** 返回对象持有的 valuesList 集合，调用方取得的是同一个容器引用。 */
    public List<ValuesClause> getValuesList() {
        return valuesList;
    }

    /** 追加 valueCause，并把传入子节点的父引用指向当前 OscarInsertStatement，使其能回溯所属语法结构。 */
    public void addValueCause(ValuesClause valueClause) {
        valueClause.setParent(this);
        valuesList.add(valueClause);
    }

    /** 读取 OscarInsertStatement 上保存的 defaultValues 标志。 */
    public boolean isDefaultValues() {
        return defaultValues;
    }

    /** 将 defaultValues 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDefaultValues(boolean defaultValues) {
        this.defaultValues = defaultValues;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 OscarInsertStatement 交给 OscarASTVisitor。访问器要求继续时，依次访问 with、表来源、列清单、valuesList 列表等，最后回调 endVisit。 */
    @Override
    public void accept0(OscarASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, with);
            this.acceptChild(visitor, tableSource);
            this.acceptChild(visitor, columns);
            this.acceptChild(visitor, valuesList);
            this.acceptChild(visitor, query);
            this.acceptChild(visitor, returning);
        }

        visitor.endVisit(this);
    }

    /** 新建 PGInsertStatement，交给 cloneTo 复制节点内容后返回。 */
    public PGInsertStatement clone() {
        PGInsertStatement x = new PGInsertStatement();
        cloneTo(x);
        return x;
    }

    /** 返回对象持有的 onConflictTarget 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getOnConflictTarget() {
        return onConflictTarget;
    }

    /** 将 onConflictTarget 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setOnConflictTarget(List<SQLExpr> onConflictTarget) {
        this.onConflictTarget = onConflictTarget;
    }

    /** 读取 OscarInsertStatement 上保存的 onConflictDoNothing 标志。 */
    public boolean isOnConflictDoNothing() {
        return onConflictDoNothing;
    }

    /** 将 onConflictDoNothing 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnConflictDoNothing(boolean onConflictDoNothing) {
        this.onConflictDoNothing = onConflictDoNothing;
    }

    /** 返回对象持有的 onConflictUpdateSetItems 集合，调用方取得的是同一个容器引用。 */
    public List<SQLUpdateSetItem> getOnConflictUpdateSetItems() {
        return onConflictUpdateSetItems;
    }

    /** 追加 conflicUpdateItem，并把传入子节点的父引用指向当前 OscarInsertStatement，使其能回溯所属语法结构。 */
    public void addConflicUpdateItem(SQLUpdateSetItem item) {
        if (onConflictUpdateSetItems == null) {
            onConflictUpdateSetItems = new ArrayList<SQLUpdateSetItem>();
        }

        item.setParent(this);
        onConflictUpdateSetItems.add(item);
    }

    /** 取得 onConflictConstraint 对应的 SQLName 子结构。 */
    public SQLName getOnConflictConstraint() {
        return onConflictConstraint;
    }

    /** 设置 onConflictConstraint，并把传入子节点的父引用指向当前 OscarInsertStatement，使其能回溯所属语法结构。 */
    public void setOnConflictConstraint(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.onConflictConstraint = x;
    }

    /** 取得 onConflictWhere 对应的 SQLExpr 子结构。 */
    public SQLExpr getOnConflictWhere() {
        return onConflictWhere;
    }

    /** 设置 onConflictWhere，并把传入子节点的父引用指向当前 OscarInsertStatement，使其能回溯所属语法结构。 */
    public void setOnConflictWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.onConflictWhere = x;
    }

    /** 取得 onConflictUpdateWhere 对应的 SQLExpr 子结构。 */
    public SQLExpr getOnConflictUpdateWhere() {
        return onConflictUpdateWhere;
    }

    /** 设置 onConflictUpdateWhere，并把传入子节点的父引用指向当前 OscarInsertStatement，使其能回溯所属语法结构。 */
    public void setOnConflictUpdateWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.onConflictUpdateWhere = x;
    }

    @Override
    public List<SQLCommentHint> getHeadHintsDirect() {
        return null;
    }
}
