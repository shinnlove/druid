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
package com.alibaba.druid.sql.dialect.presto.ast.stmt;

import com.alibaba.druid.sql.ast.statement.SQLAlterFunctionStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** presto 方言的 ALTER FUNCTION 语句节点，保存 returnsNullOnNullInput、calledOnNullInput。 */
public class PrestoAlterFunctionStatement extends SQLAlterFunctionStatement implements PrestoSQLStatement {
    public PrestoAlterFunctionStatement() {
    }

    private boolean returnsNullOnNullInput;
    private boolean calledOnNullInput;

    /** 读取 PrestoAlterFunctionStatement 上保存的 returnsNullOnNullInput 标志。 */
    public boolean isReturnsNullOnNullInput() {
        return returnsNullOnNullInput;
    }

    /** 将 returnsNullOnNullInput 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReturnsNullOnNullInput(boolean returnsNullOnNullInput) {
        this.returnsNullOnNullInput = returnsNullOnNullInput;
    }

    /** 读取 PrestoAlterFunctionStatement 上保存的 calledOnNullInput 标志。 */
    public boolean isCalledOnNullInput() {
        return calledOnNullInput;
    }

    /** 将 calledOnNullInput 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCalledOnNullInput(boolean calledOnNullInput) {
        this.calledOnNullInput = calledOnNullInput;
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof PrestoASTVisitor) {
            this.accept0((PrestoASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 PrestoAlterFunctionStatement 交给 PrestoASTVisitor。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        visitor.visit(this);
    }
}
