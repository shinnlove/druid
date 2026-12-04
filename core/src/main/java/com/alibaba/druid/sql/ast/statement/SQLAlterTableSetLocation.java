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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER TABLE SET LOCATION 语法节点，保存 location。 */
public class SQLAlterTableSetLocation extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLExpr location;

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 SQLAlterTableSetLocation，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /** 将当前 SQLAlterTableSetLocation 交给 SQLASTVisitor。访问器要求继续时，依次访问 location，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, location);
        }
        visitor.endVisit(this);
    }

}
