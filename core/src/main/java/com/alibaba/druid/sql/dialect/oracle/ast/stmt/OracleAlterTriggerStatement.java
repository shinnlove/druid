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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 ALTER TRIGGER 语句节点，保存名称节点、enable、compile。 */
public class OracleAlterTriggerStatement extends OracleStatementImpl implements OracleAlterStatement {
    private SQLName name;

    private Boolean enable;

    private boolean compile;

    /** 将当前 OracleAlterTriggerStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 读取 OracleAlterTriggerStatement 上保存的 compile 标志。 */
    public boolean isCompile() {
        return compile;
    }

    /** 将 compile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompile(boolean compile) {
        this.compile = compile;
    }

    /** 读取 OracleAlterTriggerStatement 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

}
