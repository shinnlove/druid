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
package com.alibaba.druid.sql.dialect.oscar.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.dialect.oscar.visitor.OscarASTVisitor;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oscar 方言的 DELETE 语句节点，保存 returning。 */
public class OscarDeleteStatement extends SQLDeleteStatement implements OscarStatement {
    private boolean returning;

    /** 构造时将 oscar 方言传给父类作为解析或输出上下文。 */
    public OscarDeleteStatement() {
        super(DbType.oscar);
    }

    /** 读取 OscarDeleteStatement 上保存的 returning 标志。 */
    public boolean isReturning() {
        return returning;
    }

    /** 将 returning 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReturning(boolean returning) {
        this.returning = returning;
    }

    public String getAlias() {
        if (tableSource == null) {
            return null;
        }
        return tableSource.getAlias();
    }

    /** 复用同名重载，实际传入 alias。 */
    public void setAlias(String alias) {
        this.tableSource.setAlias(alias);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 OscarDeleteStatement 交给 OscarASTVisitor。访问器要求继续时，依次访问 with、表来源、USING 子句、WHERE 筛选条件，最后回调 endVisit。 */
    @Override
    public void accept0(OscarASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, with);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, using);
            acceptChild(visitor, where);
        }

        visitor.endVisit(this);
    }

    /** 新建 OscarDeleteStatement，交给 cloneTo 复制节点内容后返回。 */
    public OscarDeleteStatement clone() {
        OscarDeleteStatement x = new OscarDeleteStatement();
        cloneTo(x);

        x.returning = returning;

        return x;
    }
}
