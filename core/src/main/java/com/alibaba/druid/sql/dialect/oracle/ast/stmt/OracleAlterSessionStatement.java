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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 ALTER SESSION 语句节点，保存子项列表。 */
public class OracleAlterSessionStatement extends OracleStatementImpl implements OracleAlterStatement {
    private List<SQLAssignItem> items = new ArrayList<SQLAssignItem>();

    /** 将当前 OracleAlterSessionStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, items);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getItems() {
        return items;
    }

    /** 更新子项列表，后续读取使用当前字段 items。 */
    public void setItems(List<SQLAssignItem> items) {
        this.items = items;
    }

}
