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
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE SET SERDE PROPERTIES 语法节点，保存 serdeProperties、ON 条件。 */
public class SQLAlterTableSetSerdeProperties extends SQLObjectImpl implements SQLAlterTableItem {
    private final List<SQLAssignItem> serdeProperties = new ArrayList<>();
    private SQLName on;

    public SQLAlterTableSetSerdeProperties() {
    }

    /** 返回对象持有的 serdeProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getSerdeProperties() {
        return serdeProperties;
    }

    /** 追加 serdeProperties，并把传入子节点的父引用指向当前 SQLAlterTableSetSerdeProperties，使其能回溯所属语法结构。 */
    public void addSerdeProperties(SQLAssignItem item) {
        item.setParent(this);
        this.serdeProperties.add(item);
    }

    /** 将当前 SQLAlterTableSetSerdeProperties 交给 SQLASTVisitor。访问器要求继续时，依次访问 serdeProperties、ON 条件，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, serdeProperties);
            acceptChild(visitor, on);
        }
        visitor.endVisit(this);
    }

    /** 取得 ON 条件对应的 SQLName 子结构。 */
    public SQLName getOn() {
        return on;
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SQLAlterTableSetSerdeProperties，使其能回溯所属语法结构。 */
    public void setOn(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.on = x;
    }
}
