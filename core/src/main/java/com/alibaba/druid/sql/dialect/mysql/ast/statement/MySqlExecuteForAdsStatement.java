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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 EXECUTE FOR ADS 语句节点，保存 action、role、targetId 等。 */
public class MySqlExecuteForAdsStatement extends MySqlStatementImpl {
    private SQLName action;
    private SQLName role;
    private SQLCharExpr targetId;
    private SQLName status;

    /** 将当前 MySqlExecuteForAdsStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 action、role、targetId、status，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, action);
            acceptChild(visitor, role);
            acceptChild(visitor, targetId);
            acceptChild(visitor, status);
        }
        visitor.endVisit(this);
    }

    /** 取得 action 对应的 SQLName 子结构。 */
    public SQLName getAction() {
        return action;
    }

    /** 把传入的 SQLName 直接保存为 action。 */
    public void setAction(SQLName action) {
        this.action = action;
    }

    /** 取得 role 对应的 SQLName 子结构。 */
    public SQLName getRole() {
        return role;
    }

    /** 把传入的 SQLName 直接保存为 role。 */
    public void setRole(SQLName role) {
        this.role = role;
    }

    /** 取得 targetId 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getTargetId() {
        return targetId;
    }

    /** 把传入的 SQLCharExpr 直接保存为 targetId。 */
    public void setTargetId(SQLCharExpr targetId) {
        this.targetId = targetId;
    }

    /** 取得 status 对应的 SQLName 子结构。 */
    public SQLName getStatus() {
        return status;
    }

    /** 把传入的 SQLName 直接保存为 status。 */
    public void setStatus(SQLName status) {
        this.status = status;
    }

    /** 以子节点列表形式暴露 action、role、targetId、status，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (action != null) {
            children.add(action);
        }
        if (role != null) {
            children.add(role);
        }
        if (targetId != null) {
            children.add(targetId);
        }
        if (status != null) {
            children.add(status);
        }
        return children;
    }
}
