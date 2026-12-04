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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributes;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 CREATE MATERIALIZED VIEW 语句节点，保存 lifyCycle、名称节点、列清单等。
 *
 * Created by wenshao on 30/06/2017.
 */
public class SQLCreateMaterializedViewStatement extends SQLStatementImpl implements OracleSegmentAttributes, SQLCreateStatement, SQLReplaceable {
    protected SQLExpr lifyCycle;
    private SQLName name;
    private List<SQLName> columns = new ArrayList<SQLName>();
    private boolean ifNotExists;

    private boolean refreshFast;
    private boolean refreshComplete;
    private boolean refreshForce;
    private boolean refreshOnCommit;
    private boolean refreshOnDemand;
    private boolean refreshStartWith;
    private boolean refreshNext;

    private boolean buildImmediate;
    private boolean buildDeferred;

    private SQLSelect query;

    // oracle
    private Integer pctfree;
    private Integer pctused;
    private Integer initrans;

    private Integer maxtrans;
    private Integer pctincrease;
    private Integer freeLists;
    private Boolean compress;
    private Integer compressLevel;
    private boolean compressForOltp;
    private Integer pctthreshold;

    private Boolean logging;
    private Boolean cache;

    protected SQLName tablespace;
    protected SQLObject storage;

    private Boolean parallel;
    private Integer parallelValue;

    private Boolean enableQueryRewrite;

    private SQLPartitionBy partitionBy;
    private SQLExpr startWith;
    private SQLExpr next;

    private boolean withRowId;

    // for ADB
    protected boolean refreshOnOverWrite;
    protected List<SQLTableElement> tableElementList = new ArrayList<SQLTableElement>();
    protected SQLName distributedByType;
    protected List<SQLName> distributedBy = new ArrayList<SQLName>();
    protected final List<SQLAssignItem> tableOptions = new ArrayList<SQLAssignItem>();
    protected SQLExpr comment;
    private List<SQLName> partitionedOn = new ArrayList<SQLName>();

    protected SQLName to;

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLName to) {
        if (to != null) {
            to.setParent(this);
        }
        this.to = to;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 取得查询主体对应的 SQLSelect 子结构。 */
    public SQLSelect getQuery() {
        return query;
    }

    /** 设置查询主体，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setQuery(SQLSelect query) {
        if (query != null) {
            query.setParent(this);
        }
        this.query = query;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 buildImmediate 标志。 */
    public boolean isBuildImmediate() {
        return buildImmediate;
    }

    /** 将 buildImmediate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBuildImmediate(boolean buildImmediate) {
        this.buildImmediate = buildImmediate;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 buildDeferred 标志。 */
    public boolean isBuildDeferred() {
        return buildDeferred;
    }

    /** 将 buildDeferred 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBuildDeferred(boolean buildDeferred) {
        this.buildDeferred = buildDeferred;
    }

    public boolean isRefresh() {
        return this.refreshFast || refreshComplete || refreshForce || refreshOnDemand || refreshOnCommit || refreshStartWith || refreshNext;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshFast 标志。 */
    public boolean isRefreshFast() {
        return refreshFast;
    }

    /** 更新 refreshFast，同一字段也在 isRefresh 中使用。 */
    public void setRefreshFast(boolean refreshFast) {
        this.refreshFast = refreshFast;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshComplete 标志。 */
    public boolean isRefreshComplete() {
        return refreshComplete;
    }

    /** 将 refreshComplete 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshComplete(boolean refreshComplete) {
        this.refreshComplete = refreshComplete;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshForce 标志。 */
    public boolean isRefreshForce() {
        return refreshForce;
    }

    /** 将 refreshForce 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshForce(boolean refreshForce) {
        this.refreshForce = refreshForce;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshOnCommit 标志。 */
    public boolean isRefreshOnCommit() {
        return refreshOnCommit;
    }

    /** 将 refreshOnCommit 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshOnCommit(boolean refreshOnCommit) {
        this.refreshOnCommit = refreshOnCommit;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshOnDemand 标志。 */
    public boolean isRefreshOnDemand() {
        return refreshOnDemand;
    }

    /** 将 refreshOnDemand 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshOnDemand(boolean refreshOnDemand) {
        this.refreshOnDemand = refreshOnDemand;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshOnOverWrite 标志。 */
    public boolean isRefreshOnOverWrite() {
        return refreshOnOverWrite;
    }

    /** 将 refreshOnOverWrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshOnOverWrite(boolean refreshOnOverWrite) {
        this.refreshOnOverWrite = refreshOnOverWrite;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshStartWith 标志。 */
    public boolean isRefreshStartWith() {
        return refreshStartWith;
    }

    /** 将 refreshStartWith 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshStartWith(boolean refreshStartWith) {
        this.refreshStartWith = refreshStartWith;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 refreshNext 标志。 */
    public boolean isRefreshNext() {
        return refreshNext;
    }

    /** 将 refreshNext 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshNext(boolean refreshNext) {
        this.refreshNext = refreshNext;
    }

    public Integer getPctfree() {
        return pctfree;
    }

    /** 将 pctfree 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctfree(Integer pctfree) {
        this.pctfree = pctfree;
    }

    public Integer getPctused() {
        return pctused;
    }

    /** 将 pctused 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctused(Integer pctused) {
        this.pctused = pctused;
    }

    public Integer getInitrans() {
        return initrans;
    }

    /** 将 initrans 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setInitrans(Integer initrans) {
        this.initrans = initrans;
    }

    public Integer getMaxtrans() {
        return maxtrans;
    }

    /** 将 maxtrans 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setMaxtrans(Integer maxtrans) {
        this.maxtrans = maxtrans;
    }

    public Integer getPctincrease() {
        return pctincrease;
    }

    /** 将 pctincrease 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctincrease(Integer pctincrease) {
        this.pctincrease = pctincrease;
    }

    public Integer getFreeLists() {
        return freeLists;
    }

    /** 将 freeLists 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setFreeLists(Integer freeLists) {
        this.freeLists = freeLists;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 compress 标志。 */
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 SQLCreateMaterializedViewStatement 保存的 compressLevel 数值。 */
    public Integer getCompressLevel() {
        return compressLevel;
    }

    /** 将 compressLevel 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressLevel(Integer compressLevel) {
        this.compressLevel = compressLevel;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 compressForOltp 标志。 */
    public boolean isCompressForOltp() {
        return compressForOltp;
    }

    /** 将 compressForOltp 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressForOltp(boolean compressForOltp) {
        this.compressForOltp = compressForOltp;
    }

    public Integer getPctthreshold() {
        return pctthreshold;
    }

    /** 将 pctthreshold 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctthreshold(Integer pctthreshold) {
        this.pctthreshold = pctthreshold;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 logging 标志。 */
    public Boolean getLogging() {
        return logging;
    }

    /** 将 logging 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogging(Boolean logging) {
        this.logging = logging;
    }

    /** 取得 tablespace 对应的 SQLName 子结构。 */
    public SQLName getTablespace() {
        return tablespace;
    }

    /** 设置 tablespace，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setTablespace(SQLName tablespace) {
        if (tablespace != null) {
            tablespace.setParent(this);
        }
        this.tablespace = tablespace;
    }

    /** 取得存储设置对应的 SQLObject 子结构。 */
    public SQLObject getStorage() {
        return storage;
    }

    /** 设置存储设置，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setStorage(SQLObject storage) {
        if (storage != null) {
            storage.setParent(this);
        }
        this.storage = storage;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 parallel 标志。 */
    public Boolean getParallel() {
        return parallel;
    }

    /** 将 parallel 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setParallel(Boolean parallel) {
        this.parallel = parallel;
    }

    /** 读取 SQLCreateMaterializedViewStatement 保存的 parallelValue 数值。 */
    public Integer getParallelValue() {
        return parallelValue;
    }

    /** 将 parallelValue 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setParallelValue(Integer parallelValue) {
        this.parallelValue = parallelValue;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 enableQueryRewrite 标志。 */
    public Boolean getEnableQueryRewrite() {
        return enableQueryRewrite;
    }

    /** 将 enableQueryRewrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnableQueryRewrite(Boolean enableQueryRewrite) {
        this.enableQueryRewrite = enableQueryRewrite;
    }

    /** 读取缓存，结果来自当前对象的 cache 字段。 */
    public Boolean getCache() {
        return cache;
    }

    /** 更新缓存，后续读取使用当前字段 cache。 */
    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    /** 取得分区子句对应的 SQLPartitionBy 子结构。 */
    public SQLPartitionBy getPartitionBy() {
        return partitionBy;
    }

    /** 返回对象持有的 tableElementList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLTableElement> getTableElementList() {
        return tableElementList;
    }

    /** 返回对象持有的 distributedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getDistributedBy() {
        return distributedBy;
    }

    /** 取得 distributedByType 对应的 SQLName 子结构。 */
    public SQLName getDistributedByType() {
        return distributedByType;
    }

    /** 设置 distributedByType，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setDistributedByType(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.distributedByType = x;
    }

    /** 取得 startWith 对应的 SQLExpr 子结构。 */
    public SQLExpr getStartWith() {
        return startWith;
    }

    /** 设置 startWith，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setStartWith(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.startWith = x;
    }

    /** 取得 next 对应的 SQLExpr 子结构。 */
    public SQLExpr getNext() {
        return next;
    }

    /** 设置 next，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setNext(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.next = x;
    }

    /** 设置分区子句，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setPartitionBy(SQLPartitionBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitionBy = x;
    }

    /** 读取 SQLCreateMaterializedViewStatement 上保存的 withRowId 标志。 */
    public boolean isWithRowId() {
        return withRowId;
    }

    /** 将 withRowId 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithRowId(boolean withRowId) {
        this.withRowId = withRowId;
    }

    /** 返回对象持有的 partitionedOn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getPartitionedOn() {
        return partitionedOn;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        assignItem.setParent(this);
        tableOptions.add(assignItem);
    }

    /** 返回对象持有的 tableOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getTableOptions() {
        return tableOptions;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public SQLExpr getOption(String name) {
        if (name == null) {
            return null;
        }

        long hash64 = FnvHash.hashCode64(name);

        for (SQLAssignItem item : tableOptions) {
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    return item.getValue();
                }
            }
        }

        return null;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.comment = x;
    }

    /** 取得 lifyCycle 对应的 SQLExpr 子结构。 */
    public SQLExpr getLifyCycle() {
        return lifyCycle;
    }

    /** 设置 lifyCycle，并把传入子节点的父引用指向当前 SQLCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setLifyCycle(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.lifyCycle = x;
    }

    /** 将当前 SQLCreateMaterializedViewStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、列清单、分区子句、查询主体等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, columns);
            acceptChild(visitor, partitionBy);
            acceptChild(visitor, query);
            acceptChild(visitor, tableElementList);
            acceptChild(visitor, distributedBy);
            acceptChild(visitor, distributedByType);
            acceptChild(visitor, startWith);
            acceptChild(visitor, next);
            acceptChild(visitor, tableOptions);
            acceptChild(visitor, comment);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新名称节点、next、startWith。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (expr == name) {
            setName((SQLName) target);
            return true;
        }
        if (expr == next) {
            setNext(target);
            return true;
        }
        if (expr == startWith) {
            setStartWith(target);
            return true;
        }
        return false;
    }
}
