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

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER TABLE ALTER COLUMN 语法节点，保存 originColumn、列节点、setNotNull 等。 */
public class SQLAlterTableAlterColumn extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLName originColumn;
    private SQLColumnDefinition column;
    private boolean setNotNull;
    private boolean dropNotNull;
    private SQLExpr setDefault;
    private boolean dropDefault;
    private boolean first;
    private SQLName after;
    private SQLDataType dataType;
    private boolean toFirst;
    // PostgreSQL: ALTER COLUMN col TYPE <type> USING <expr>
    private SQLExpr using;

    /** 将当前 SQLAlterTableAlterColumn 交给 SQLASTVisitor。访问器要求继续时，依次访问列节点、setDefault、USING 子句，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, column);
            acceptChild(visitor, setDefault);
            acceptChild(visitor, using);
        }
        visitor.endVisit(this);
    }

    /** 取得 USING 子句对应的 SQLExpr 子结构。 */
    public SQLExpr getUsing() {
        return using;
    }

    /** 设置 USING 子句，并把传入子节点的父引用指向当前 SQLAlterTableAlterColumn，使其能回溯所属语法结构。 */
    public void setUsing(SQLExpr using) {
        if (using != null) {
            using.setParent(this);
        }
        this.using = using;
    }

    /** 取得列节点对应的 SQLColumnDefinition 子结构。 */
    public SQLColumnDefinition getColumn() {
        return column;
    }

    /** 设置列节点，并把传入子节点的父引用指向当前 SQLAlterTableAlterColumn，使其能回溯所属语法结构。 */
    public void setColumn(SQLColumnDefinition column) {
        this.column = column;
        column.setParent(this);
    }

    /** 读取 SQLAlterTableAlterColumn 上保存的 setNotNull 标志。 */
    public boolean isSetNotNull() {
        return setNotNull;
    }

    /** 将 setNotNull 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSetNotNull(boolean setNotNull) {
        this.setNotNull = setNotNull;
    }

    /** 读取 SQLAlterTableAlterColumn 上保存的 dropNotNull 标志。 */
    public boolean isDropNotNull() {
        return dropNotNull;
    }

    /** 将 dropNotNull 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDropNotNull(boolean dropNotNull) {
        this.dropNotNull = dropNotNull;
    }

    /** 取得 setDefault 对应的 SQLExpr 子结构。 */
    public SQLExpr getSetDefault() {
        return setDefault;
    }

    /** 把传入的 SQLExpr 直接保存为 setDefault。 */
    public void setSetDefault(SQLExpr setDefault) {
        this.setDefault = setDefault;
    }

    /** 读取 SQLAlterTableAlterColumn 上保存的 dropDefault 标志。 */
    public boolean isDropDefault() {
        return dropDefault;
    }

    /** 将 dropDefault 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDropDefault(boolean dropDefault) {
        this.dropDefault = dropDefault;
    }

    /** 取得 originColumn 对应的 SQLName 子结构。 */
    public SQLName getOriginColumn() {
        return originColumn;
    }

    /** 设置 originColumn，并把传入子节点的父引用指向当前 SQLAlterTableAlterColumn，使其能回溯所属语法结构。 */
    public void setOriginColumn(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.originColumn = x;
    }

    /** 读取 SQLAlterTableAlterColumn 上保存的 first 标志。 */
    public boolean isFirst() {
        return first;
    }

    /** 将 first 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFirst(boolean x) {
        this.first = x;
    }

    /** 取得 after 对应的 SQLName 子结构。 */
    public SQLName getAfter() {
        return after;
    }

    /** 设置 after，并把传入子节点的父引用指向当前 SQLAlterTableAlterColumn，使其能回溯所属语法结构。 */
    public void setAfter(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.after = x;
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return dataType;
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLAlterTableAlterColumn，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dataType = x;
    }
}
