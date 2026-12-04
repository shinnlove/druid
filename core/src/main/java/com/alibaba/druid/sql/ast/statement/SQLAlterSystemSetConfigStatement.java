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

import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER SYSTEM SET CONFIG 语句节点，保存选项集合。 */
public class SQLAlterSystemSetConfigStatement extends SQLStatementImpl implements SQLAlterStatement {
    private List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SQLAlterSystemSetConfigStatement，使其能回溯所属语法结构。 */
    public void addOption(SQLAssignItem item) {
        item.setParent(this);
        this.options.add(item);
    }

    /** 将当前 SQLAlterSystemSetConfigStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问选项集合，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, options);
        }
        visitor.endVisit(this);
    }

}
