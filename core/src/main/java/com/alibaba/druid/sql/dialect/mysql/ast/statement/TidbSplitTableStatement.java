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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 TIDB SPLIT TABLE 语句节点，保存 splitSyntaxOptionRegionFor、splitSyntaxOptionPartition、表名等。
 *
 * @author lizongbo
 * @see  <a href="https://docs.pingcap.com/zh/tidb/stable/sql-statement-split-region">...</a>
 */
public class TidbSplitTableStatement extends MySqlStatementImpl {
    //region for
    private boolean splitSyntaxOptionRegionFor;
    //partition
    private boolean splitSyntaxOptionPartition;

    private SQLExprTableSource tableName;

    private List<SQLExpr> partitionNameListOptions = new ArrayList<>();

    private SQLName indexName;

    private List<List<SQLExpr>> splitOptionBys = new ArrayList<>();
    private List<SQLExpr> splitOptionBetween;
    private List<SQLExpr> splitOptionAnd;
    private long splitOptionRegions;

    /** 读取 TidbSplitTableStatement 上保存的 splitSyntaxOptionRegionFor 标志。 */
    public boolean isSplitSyntaxOptionRegionFor() {
        return splitSyntaxOptionRegionFor;
    }

    /** 将 splitSyntaxOptionRegionFor 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSplitSyntaxOptionRegionFor(boolean splitSyntaxOptionRegionFor) {
        this.splitSyntaxOptionRegionFor = splitSyntaxOptionRegionFor;
    }

    /** 读取 TidbSplitTableStatement 上保存的 splitSyntaxOptionPartition 标志。 */
    public boolean isSplitSyntaxOptionPartition() {
        return splitSyntaxOptionPartition;
    }

    /** 将 splitSyntaxOptionPartition 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSplitSyntaxOptionPartition(boolean splitSyntaxOptionPartition) {
        this.splitSyntaxOptionPartition = splitSyntaxOptionPartition;
    }

    /** 取得表名对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableName() {
        return tableName;
    }

    /** 把传入的 SQLExprTableSource 直接保存为表名。 */
    public void setTableName(SQLExprTableSource tableName) {
        this.tableName = tableName;
    }

    /** 返回对象持有的 partitionNameListOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartitionNameListOptions() {
        return partitionNameListOptions;
    }

    /** 将 partitionNameListOptions 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setPartitionNameListOptions(List<SQLExpr> partitionNameListOptions) {
        this.partitionNameListOptions = partitionNameListOptions;
    }

    /** 取得索引名对应的 SQLName 子结构。 */
    public SQLName getIndexName() {
        return indexName;
    }

    /** 把传入的 SQLName 直接保存为索引名。 */
    public void setIndexName(SQLName indexName) {
        this.indexName = indexName;
    }

    /** 返回对象持有的 splitOptionBys 集合，调用方取得的是同一个容器引用。 */
    public List<List<SQLExpr>> getSplitOptionBys() {
        return splitOptionBys;
    }

    /** 将 splitOptionBys 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setSplitOptionBys(List<List<SQLExpr>> splitOptionBys) {
        this.splitOptionBys = splitOptionBys;
    }

    /** 返回对象持有的 splitOptionBetween 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSplitOptionBetween() {
        return splitOptionBetween;
    }

    /** 将 splitOptionBetween 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setSplitOptionBetween(List<SQLExpr> splitOptionBetween) {
        this.splitOptionBetween = splitOptionBetween;
    }

    /** 返回对象持有的 splitOptionAnd 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSplitOptionAnd() {
        return splitOptionAnd;
    }

    /** 将 splitOptionAnd 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setSplitOptionAnd(List<SQLExpr> splitOptionAnd) {
        this.splitOptionAnd = splitOptionAnd;
    }

    public long getSplitOptionRegions() {
        return splitOptionRegions;
    }

    /** 将 splitOptionRegions 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setSplitOptionRegions(long splitOptionRegions) {
        this.splitOptionRegions = splitOptionRegions;
    }

    /** 将当前 TidbSplitTableStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.getTableName().accept(visitor);
        }
        visitor.endVisit(this);
    }
}
