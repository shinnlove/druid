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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ROLLBACK 语句节点，保存 to、chain、release 等。 */
public class SQLRollbackStatement extends SQLStatementImpl {
    private SQLName to;

    // for mysql
    private Boolean chain;
    private Boolean release;
    private SQLExpr force;

    public SQLRollbackStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLRollbackStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLRollbackStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 to、force，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, to);

            acceptChild(visitor, force);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 to、force，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (to != null) {
            children.add(to);
        }
        if (force != null) {
            children.add(force);
        }
        return children;
    }

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 把传入的 SQLName 直接保存为 to。 */
    public void setTo(SQLName to) {
        this.to = to;
    }

    /** 读取 SQLRollbackStatement 上保存的 chain 标志。 */
    public Boolean getChain() {
        return chain;
    }

    /** 将 chain 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setChain(Boolean chain) {
        this.chain = chain;
    }

    /** 读取 SQLRollbackStatement 上保存的 release 标志。 */
    public Boolean getRelease() {
        return release;
    }

    /** 将 release 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRelease(Boolean release) {
        this.release = release;
    }

    /** 取得 force 对应的 SQLExpr 子结构。 */
    public SQLExpr getForce() {
        return force;
    }

    /** 把传入的 SQLExpr 直接保存为 force。 */
    public void setForce(SQLExpr force) {
        this.force = force;
    }

}
