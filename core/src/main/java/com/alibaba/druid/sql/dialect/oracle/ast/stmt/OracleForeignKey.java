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
import com.alibaba.druid.sql.ast.statement.SQLForeignKeyImpl;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 FOREIGN KEY 语法节点，保存 USING 子句、exceptionsInto、initially 等。 */
public class OracleForeignKey extends SQLForeignKeyImpl implements OracleConstraint, OracleSQLObject {
    private OracleUsingIndexClause using;
    private SQLName exceptionsInto;
    private Initially initially;
    private Boolean deferrable;

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof OracleASTVisitor) {
            accept0((OracleASTVisitor) visitor);
            return;
        }

        super.accept(visitor);
    }

    /** 将当前 OracleForeignKey 交给 OracleASTVisitor。访问器要求继续时，依次访问 USING 子句、exceptionsInto，最后回调 endVisit。 */
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getReferencedTableName());
            acceptChild(visitor, this.getReferencingColumns());
            acceptChild(visitor, this.getReferencedColumns());

            acceptChild(visitor, using);
            acceptChild(visitor, exceptionsInto);
        }
        visitor.endVisit(this);
    }

    /** 读取 OracleForeignKey 上保存的 deferrable 标志。 */
    public Boolean getDeferrable() {
        return deferrable;
    }

    /** 将 deferrable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeferrable(Boolean deferrable) {
        this.deferrable = deferrable;
    }

    /** 取得 initially 的 Initially 表示，供解析后的节点读取使用。 */
    public Initially getInitially() {
        return initially;
    }

    /** 用传入的 Initially 替换当前 Initially 属性引用。 */
    public void setInitially(Initially initially) {
        this.initially = initially;
    }

    /** 取得 exceptionsInto 对应的 SQLName 子结构。 */
    public SQLName getExceptionsInto() {
        return exceptionsInto;
    }

    /** 把传入的 SQLName 直接保存为 exceptionsInto。 */
    public void setExceptionsInto(SQLName exceptionsInto) {
        this.exceptionsInto = exceptionsInto;
    }

    /** 取得 USING 子句对应的 OracleUsingIndexClause 子结构。 */
    public OracleUsingIndexClause getUsing() {
        return using;
    }

    /** 设置 USING 子句，并把传入子节点的父引用指向当前 OracleForeignKey，使其能回溯所属语法结构。 */
    public void setUsing(OracleUsingIndexClause using) {
        if (using != null) {
            using.setParent(this);
        }
        this.using = using;
    }

    /** 将当前节点内容复制到目标对象，USING 子句、exceptionsInto 使用各自的 clone 复制。 */
    public void cloneTo(OracleForeignKey x) {
        super.cloneTo(x);
        if (using != null) {
            x.setUsing(using.clone());
        }
        if (exceptionsInto != null) {
            x.setExceptionsInto(exceptionsInto.clone());
        }
        x.initially = initially;
        x.deferrable = deferrable;
    }

    /** 新建 OracleForeignKey，交给 cloneTo 复制节点内容后返回。 */
    public OracleForeignKey clone() {
        OracleForeignKey x = new OracleForeignKey();
        cloneTo(x);
        return x;
    }
}
