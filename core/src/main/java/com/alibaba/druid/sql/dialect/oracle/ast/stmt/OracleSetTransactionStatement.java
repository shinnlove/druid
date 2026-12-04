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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 SET TRANSACTION 语句节点，保存 readOnly、write、名称节点。 */
public class OracleSetTransactionStatement extends OracleStatementImpl implements OracleStatement {
    private boolean readOnly;
    private boolean write;

    private SQLExpr name;

    /** 将当前 OracleSetTransactionStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 把传入的 SQLExpr 直接保存为名称节点。 */
    public void setName(SQLExpr name) {
        this.name = name;
    }

    /** 读取 OracleSetTransactionStatement 上保存的 readOnly 标志。 */
    public boolean isReadOnly() {
        return readOnly;
    }

    /** 将 readOnly 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
    }

    /** 读取 OracleSetTransactionStatement 上保存的 write 标志。 */
    public boolean isWrite() {
        return write;
    }

    /** 将 write 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWrite(boolean write) {
        this.write = write;
    }
}
