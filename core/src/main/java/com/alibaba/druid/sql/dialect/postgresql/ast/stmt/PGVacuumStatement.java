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
 * postgresql 方言的 VACUUM 语句节点，保存 full、freeze、verbose 等。
 *
 * @author lizongbo
 * @see <a href="https://www.postgresql.org/docs/current/sql-vacuum.html">VACUUM — garbage-collect and optionally analyze a database</a>
 */
public class PGVacuumStatement extends SQLStatementImpl implements PGSQLStatement {
    private boolean full;
    private boolean freeze;
    private boolean verbose;
    private boolean skipLocked;
    private boolean analyze;
    private boolean disablePageSkipping;
    private boolean processToast;
    private boolean truncate;
    // gaussDb specific
    private boolean deltaMerge;
    private boolean hdfsDirectory;
    private List<SQLExprTableSource> tableSources = new ArrayList<>();

    public PGVacuumStatement(DbType dbType) {
        super.dbType = dbType;
    }

    /** 读取 PGVacuumStatement 上保存的 verbose 标志。 */
    public boolean isVerbose() {
        return verbose;
    }

    /** 将 verbose 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    /** 读取 PGVacuumStatement 上保存的 skipLocked 标志。 */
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

    /** 读取 PGVacuumStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /** 读取 PGVacuumStatement 上保存的 freeze 标志。 */
    public boolean isFreeze() {
        return freeze;
    }

    /** 将 freeze 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFreeze(boolean freeze) {
        this.freeze = freeze;
    }

    /** 读取 PGVacuumStatement 上保存的 analyze 标志。 */
    public boolean isAnalyze() {
        return analyze;
    }

    /** 将 analyze 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAnalyze(boolean analyze) {
        this.analyze = analyze;
    }

    /** 读取 PGVacuumStatement 上保存的 disablePageSkipping 标志。 */
    public boolean isDisablePageSkipping() {
        return disablePageSkipping;
    }

    /** 将 disablePageSkipping 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisablePageSkipping(boolean disablePageSkipping) {
        this.disablePageSkipping = disablePageSkipping;
    }

    /** 读取 PGVacuumStatement 上保存的 processToast 标志。 */
    public boolean isProcessToast() {
        return processToast;
    }

    /** 将 processToast 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setProcessToast(boolean processToast) {
        this.processToast = processToast;
    }

    /** 读取 PGVacuumStatement 上保存的 truncate 标志。 */
    public boolean isTruncate() {
        return truncate;
    }

    /** 将 truncate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setTruncate(boolean truncate) {
        this.truncate = truncate;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGVacuumStatement 交给 PGASTVisitor。访问器要求继续时，依次访问 tableSources，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSources);
        }
        visitor.endVisit(this);
    }

    /** 读取 PGVacuumStatement 上保存的 deltaMerge 标志。 */
    public boolean isDeltaMerge() {
        return deltaMerge;
    }

    /** 将 deltaMerge 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeltaMerge(boolean deltaMerge) {
        this.deltaMerge = deltaMerge;
    }

    /** 读取 PGVacuumStatement 上保存的 hdfsDirectory 标志。 */
    public boolean isHdfsDirectory() {
        return hdfsDirectory;
    }

    /** 将 hdfsDirectory 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHdfsDirectory(boolean hdfsDirectory) {
        this.hdfsDirectory = hdfsDirectory;
    }
}
