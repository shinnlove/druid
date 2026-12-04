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
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * postgresql 方言的 ANALYZE 语句节点，保存 verbose、skipLocked、tableSources。
 *
 * @author lizongbo
 * @see <a href="https://www.postgresql.org/docs/current/sql-analyze.html">ANALYZE — collect statistics about a database</a>
 */
public class PGAnalyzeStatement extends SQLStatementImpl implements PGSQLStatement {
    private boolean verbose;
    private boolean skipLocked;
    private List<SQLExprTableSource> tableSources = new ArrayList<>();

    public PGAnalyzeStatement(DbType dbType) {
        super.dbType = dbType;
    }

    /** 读取 PGAnalyzeStatement 上保存的 verbose 标志。 */
    public boolean isVerbose() {
        return verbose;
    }

    /** 将 verbose 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    /** 读取 PGAnalyzeStatement 上保存的 skipLocked 标志。 */
    public boolean isSkipLocked() {
        return skipLocked;
    }

    /** 将 skipLocked 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSkipLocked(boolean skipLocked) {
        this.skipLocked = skipLocked;
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTableSources() {
        return tableSources;
    }

    /** 将 tableSources 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setTableSources(List<SQLExprTableSource> tableSources) {
        this.tableSources = tableSources;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGAnalyzeStatement 交给 PGASTVisitor。访问器要求继续时，依次访问 tableSources，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSources);
        }
        visitor.endVisit(this);
    }
}
