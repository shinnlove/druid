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
package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLIndex;
import com.alibaba.druid.sql.ast.statement.SQLTableConstraint;
import com.alibaba.druid.sql.ast.statement.SQLUnique;
import com.alibaba.druid.sql.ast.statement.SQLUniqueConstraint;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** mysql 方言的 KEY 语法节点。 */
public class MySqlKey extends SQLUnique implements SQLUniqueConstraint, SQLTableConstraint, SQLIndex {
    public MySqlKey() {
        dbType = DbType.mysql;
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        }
    }

    /** 将当前 MySqlKey 交给 MySqlASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getColumns());
            acceptChild(visitor, this.getName());
        }
        visitor.endVisit(this);
    }

    /** 由 indexDefinition.getOptions 完成返回值计算。 */
    public String getIndexType() {
        return indexDefinition.getOptions().getIndexType();
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setIndexType(String indexType) {
        indexDefinition.getOptions().setIndexType(indexType);
    }

    /** 由 indexDefinition.hasConstraint 完成返回值计算。 */
    public boolean isHasConstraint() {
        return indexDefinition.hasConstraint();
    }

    /** 由 indexDefinition.setHasConstraint 完成当前操作。 */
    public void setHasConstraint(boolean hasConstraint) {
        indexDefinition.setHasConstraint(hasConstraint);
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(MySqlKey x) {
        super.cloneTo(x);
    }

    /** 新建 MySqlKey，交给 cloneTo 复制节点内容后返回。 */
    public MySqlKey clone() {
        MySqlKey x = new MySqlKey();
        cloneTo(x);
        return x;
    }

    /** 由 indexDefinition.getOptions 完成返回值计算。 */
    public SQLExpr getKeyBlockSize() {
        return indexDefinition.getOptions().getKeyBlockSize();
    }

    /** 由 indexDefinition.getOptions 完成当前操作。 */
    public void setKeyBlockSize(SQLExpr x) {
        indexDefinition.getOptions().setKeyBlockSize(x);
    }
}
