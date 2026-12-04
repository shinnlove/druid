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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 OPTIMIZE 语句节点，保存 tableSources、cluster、isFinal 等。 */
public class SQLOptimizeStatement extends SQLStatementImpl {
    protected final List<SQLExprTableSource> tableSources = new ArrayList<SQLExprTableSource>();
    protected SQLName cluster;

    boolean isFinal;
    boolean deduplicate;
    SQLExpr deduplicateBy;

    /** 读取 SQLOptimizeStatement 上保存的 isFinal 标志。 */
    public boolean isFinal() {
        return isFinal;
    }

    /** 将 isFinal 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFinal(boolean isFinal) {
        this.isFinal = isFinal;
    }

    /** 读取 SQLOptimizeStatement 上保存的 deduplicate 标志。 */
    public boolean isDeduplicate() {
        return deduplicate;
    }

    /** 将 deduplicate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeduplicate(boolean deduplicate) {
        this.deduplicate = deduplicate;
    }

    /** 取得 deduplicateBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getDeduplicateBy() {
        return deduplicateBy;
    }

    /** 把传入的 SQLExpr 直接保存为 deduplicateBy。 */
    public void setDeduplicateBy(SQLExpr deduplicateBy) {
        this.deduplicateBy = deduplicateBy;
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTableSources() {
        return tableSources;
    }

    /** 追加表来源，并把传入子节点的父引用指向当前 SQLOptimizeStatement，使其能回溯所属语法结构。 */
    public void addTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSources.add(tableSource);
    }

    /** 取得 cluster 对应的 SQLName 子结构。 */
    public SQLName getCluster() {
        return cluster;
    }

    /** 把传入的 SQLName 直接保存为 cluster。 */
    public void setCluster(SQLName cluster) {
        this.cluster = cluster;
    }

    /** 将当前 SQLOptimizeStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tableSources、cluster，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSources);
            acceptChild(visitor, cluster);
        }
        visitor.endVisit(this);
    }

}
