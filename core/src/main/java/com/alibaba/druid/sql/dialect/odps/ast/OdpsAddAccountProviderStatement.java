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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** odps 方言的 ADD ACCOUNT PROVIDER 语句节点，保存提供方。 */
public class OdpsAddAccountProviderStatement extends SQLStatementImpl {
    private SQLName provider;

    /** 构造时将 odps 方言传给父类作为解析或输出上下文。 */
    public OdpsAddAccountProviderStatement() {
        super(DbType.odps);
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OdpsASTVisitor) visitor);
    }

    /** 将当前 OdpsAddAccountProviderStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问提供方，最后回调 endVisit。 */
    public void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, provider);
        }
        visitor.endVisit(this);
    }

    /** 取得提供方对应的 SQLName 子结构。 */
    public SQLName getProvider() {
        return provider;
    }

    /** 设置提供方，并把传入子节点的父引用指向当前 OdpsAddAccountProviderStatement，使其能回溯所属语法结构。 */
    public void setProvider(SQLName provider) {
        if (provider != null) {
            provider.setParent(this);
        }
        this.provider = provider;
    }
}
