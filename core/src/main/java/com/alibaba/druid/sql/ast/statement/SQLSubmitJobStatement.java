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

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SUBMIT JOB 语句节点，保存 await、statment。 */
public class SQLSubmitJobStatement extends SQLStatementImpl {
    private boolean await;
    private SQLStatement statment;

    /** 将当前 SQLSubmitJobStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 statment，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, statment);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 statment，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        ArrayList<SQLObject> children = new ArrayList<SQLObject>();
        children.add(statment);
        return children;
    }

    /** 读取 SQLSubmitJobStatement 上保存的 await 标志。 */
    public boolean isAwait() {
        return await;
    }

    /** 将 await 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAwait(boolean await) {
        this.await = await;
    }

    /** 取得 statment 对应的 SQLStatement 子结构。 */
    public SQLStatement getStatment() {
        return statment;
    }

    /** 把传入的 SQLStatement 直接保存为 statment。 */
    public void setStatment(SQLStatement statment) {
        this.statment = statment;
    }

    /** 构造 SQLSubmitJobStatement 的副本，statment 使用各自的 clone 复制。 */
    public SQLSubmitJobStatement clone() {
        SQLSubmitJobStatement x = new SQLSubmitJobStatement();

        if (statment != null) {
            x.setStatment(statment.clone());
        }
        return x;
    }
}
