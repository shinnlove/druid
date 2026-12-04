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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLE ALTER COLUMN 语法节点，保存列节点、visibleType、dropDefault 等。 */
public class MySqlAlterTableAlterColumn extends MySqlObjectImpl implements SQLAlterTableItem {
    private SQLName column;
    private String visibleType;
    private boolean dropDefault;
    private SQLExpr defaultExpr;

    /** 将当前 MySqlAlterTableAlterColumn 交给 MySqlASTVisitor。访问器要求继续时，依次访问列节点、默认表达式，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, column);
            acceptChild(visitor, defaultExpr);
        }
        visitor.endVisit(this);
    }

    /** 读取 MySqlAlterTableAlterColumn 上保存的 dropDefault 标志。 */
    public boolean isDropDefault() {
        return dropDefault;
    }

    /** 将 dropDefault 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDropDefault(boolean dropDefault) {
        this.dropDefault = dropDefault;
    }

    /** 读取 MySqlAlterTableAlterColumn 保存的 visibleType 字符串。 */
    public String getVisibleType() {
        return visibleType;
    }

    /** 将 visibleType 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setVisibleType(String visibleType) {
        this.visibleType = visibleType;
    }

    /** 取得默认表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getDefaultExpr() {
        return defaultExpr;
    }

    /** 把传入的 SQLExpr 直接保存为默认表达式。 */
    public void setDefaultExpr(SQLExpr defaultExpr) {
        this.defaultExpr = defaultExpr;
    }

    /** 取得列节点对应的 SQLName 子结构。 */
    public SQLName getColumn() {
        return column;
    }

    /** 把传入的 SQLName 直接保存为列节点。 */
    public void setColumn(SQLName column) {
        this.column = column;
    }

}
