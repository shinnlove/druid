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
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKey;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKeyImpl;
import com.alibaba.druid.sql.ast.statement.SQLTableConstraint;
import com.alibaba.druid.sql.ast.statement.SQLTableElement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 PRIMARY KEY 语法节点，保存 USING 子句、exceptionsInto、enable 等。 */
public class OraclePrimaryKey extends SQLPrimaryKeyImpl implements OracleConstraint, SQLPrimaryKey, SQLTableElement, SQLTableConstraint {
    private OracleUsingIndexClause using;
    private SQLName exceptionsInto;
    private Boolean enable;
    private Initially initially;
    private Boolean deferrable;

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OraclePrimaryKey 交给 OracleASTVisitor。访问器要求继续时，依次访问 USING 子句、exceptionsInto，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getName());
            acceptChild(visitor, getColumns());
            acceptChild(visitor, using);
            acceptChild(visitor, exceptionsInto);
        }
        visitor.endVisit(this);
    }

    /** 读取 OraclePrimaryKey 上保存的 deferrable 标志。 */
    public Boolean getDeferrable() {
        return deferrable;
    }

    /** 将 deferrable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeferrable(Boolean deferrable) {
        this.deferrable = deferrable;
    }

    /** 取得 USING 子句对应的 OracleUsingIndexClause 子结构。 */
    public OracleUsingIndexClause getUsing() {
        return using;
    }

    /** 把传入的 OracleUsingIndexClause 直接保存为 USING 子句。 */
    public void setUsing(OracleUsingIndexClause using) {
        this.using = using;
    }

    /** 取得 exceptionsInto 对应的 SQLName 子结构。 */
    public SQLName getExceptionsInto() {
        return exceptionsInto;
    }

    /** 把传入的 SQLName 直接保存为 exceptionsInto。 */
    public void setExceptionsInto(SQLName exceptionsInto) {
        this.exceptionsInto = exceptionsInto;
    }

    /** 读取 OraclePrimaryKey 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 取得 initially 的 Initially 表示，供解析后的节点读取使用。 */
    public Initially getInitially() {
        return initially;
    }

    /** 用传入的 Initially 替换当前 Initially 属性引用。 */
    public void setInitially(Initially initially) {
        this.initially = initially;
    }

    /** 将当前节点内容复制到目标对象，USING 子句、exceptionsInto 使用各自的 clone 复制。 */
    public void cloneTo(OraclePrimaryKey x) {
        super.cloneTo(x);
        if (using != null) {
            x.setUsing(using.clone());
        }
        if (exceptionsInto != null) {
            x.setExceptionsInto(exceptionsInto.clone());
        }
        x.enable = enable;
        x.initially = initially;
        x.deferrable = deferrable;
    }

    /** 新建 OraclePrimaryKey，交给 cloneTo 复制节点内容后返回。 */
    public OraclePrimaryKey clone() {
        OraclePrimaryKey x = new OraclePrimaryKey();
        cloneTo(x);
        return x;
    }
}
