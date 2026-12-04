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

/** oracle 方言的 ALTER TABLE SHRINK SPACE 语法节点，保存 compact、级联标志、check。 */
public class OracleAlterTableShrinkSpace extends OracleAlterTableItem {
    private boolean compact;

    private boolean cascade;

    private boolean check;

    /** 将当前 OracleAlterTableShrinkSpace 交给 OracleASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 OracleAlterTableShrinkSpace 上保存的 compact 标志。 */
    public boolean isCompact() {
        return compact;
    }

    /** 将 compact 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompact(boolean compact) {
        this.compact = compact;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 读取 OracleAlterTableShrinkSpace 上保存的 check 标志。 */
    public boolean isCheck() {
        return check;
    }

    /** 将 check 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCheck(boolean check) {
        this.check = check;
    }
}
