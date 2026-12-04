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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLE CHANGE COLUMN 语法节点，保存列名、newColumnDefinition、first 等。 */
public class MySqlAlterTableChangeColumn extends MySqlObjectImpl implements SQLAlterTableItem {
    private SQLName columnName;

    private SQLColumnDefinition newColumnDefinition;

    private boolean first;

    private SQLName firstColumn;
    private SQLName afterColumn;

    /**
     * 将当前 MySqlAlterTableChangeColumn 交给 MySqlASTVisitor。访问器要求继续时，依次访问列名、newColumnDefinition、firstColumn、afterColumn，最后回调 endVisit。
     */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columnName);
            acceptChild(visitor, newColumnDefinition);

            acceptChild(visitor, firstColumn);
            acceptChild(visitor, afterColumn);
        }
        visitor.endVisit(this);
    }

    /** 取得 firstColumn 对应的 SQLName 子结构。 */
    public SQLName getFirstColumn() {
        return firstColumn;
    }

    /** 把传入的 SQLName 直接保存为 firstColumn。 */
    public void setFirstColumn(SQLName firstColumn) {
        this.firstColumn = firstColumn;
    }

    /** 取得 afterColumn 对应的 SQLName 子结构。 */
    public SQLName getAfterColumn() {
        return afterColumn;
    }

    /** 把传入的 SQLName 直接保存为 afterColumn。 */
    public void setAfterColumn(SQLName afterColumn) {
        this.afterColumn = afterColumn;
    }

    /** 取得列名对应的 SQLName 子结构。 */
    public SQLName getColumnName() {
        return columnName;
    }

    /** 把传入的 SQLName 直接保存为列名。 */
    public void setColumnName(SQLName columnName) {
        this.columnName = columnName;
    }

    /** 取得 newColumnDefinition 对应的 SQLColumnDefinition 子结构。 */
    public SQLColumnDefinition getNewColumnDefinition() {
        return newColumnDefinition;
    }

    /** 把传入的 SQLColumnDefinition 直接保存为 newColumnDefinition。 */
    public void setNewColumnDefinition(SQLColumnDefinition newColumnDefinition) {
        this.newColumnDefinition = newColumnDefinition;
    }

    /** 读取 MySqlAlterTableChangeColumn 上保存的 first 标志。 */
    public boolean isFirst() {
        return first;
    }

    /** 将 first 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFirst(boolean first) {
        this.first = first;
    }

}
