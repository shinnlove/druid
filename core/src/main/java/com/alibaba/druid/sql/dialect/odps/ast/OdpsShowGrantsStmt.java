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
package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** odps 方言的 SHOW GRANTS STMT 语法节点，保存 label、用户标识、objectType。 */
public class OdpsShowGrantsStmt extends SQLStatementImpl {
    private boolean label;

    private SQLExpr user;

    private SQLExpr objectType;

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OdpsASTVisitor) visitor);
    }

    /** 将当前 OdpsShowGrantsStmt 交给 OdpsASTVisitor。访问器要求继续时，依次访问用户标识、objectType，最后回调 endVisit。 */
    public void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, user);
            acceptChild(visitor, objectType);
        }
        visitor.endVisit(this);
    }

    /** 取得用户标识对应的 SQLExpr 子结构。 */
    public SQLExpr getUser() {
        return user;
    }

    /** 设置用户标识，并把传入子节点的父引用指向当前 OdpsShowGrantsStmt，使其能回溯所属语法结构。 */
    public void setUser(SQLExpr user) {
        if (user != null) {
            user.setParent(this);
        }
        this.user = user;
    }

    /** 取得 objectType 对应的 SQLExpr 子结构。 */
    public SQLExpr getObjectType() {
        return objectType;
    }

    /** 设置 objectType，并把传入子节点的父引用指向当前 OdpsShowGrantsStmt，使其能回溯所属语法结构。 */
    public void setObjectType(SQLExpr objectType) {
        if (objectType != null) {
            objectType.setParent(this);
        }
        this.objectType = objectType;
    }

    /** 读取 OdpsShowGrantsStmt 上保存的 label 标志。 */
    public boolean isLabel() {
        return label;
    }

    /** 将 label 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabel(boolean label) {
        this.label = label;
    }
}
