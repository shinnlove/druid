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

import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 ALTER TABLE ROW MOVEMENT 语法节点，保存 enable。 */
public class OracleAlterTableRowMovement extends OracleAlterTableItem {
    /**
     * true:ENABLE,false:DISABLE
     */
    private boolean enable;

    /** 将当前 OracleAlterTableRowMovement 交给 OracleASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 OracleAlterTableRowMovement 上保存的 enable 标志。 */
    public boolean isEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(boolean enable) {
        this.enable = enable;
    }
}
